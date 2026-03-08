package com.fanlab.push.application.service.impl;

import com.fanlab.push.application.service.DailyDataUpdateService;
import com.fanlab.push.application.service.UpdateResult;
import com.fanlab.push.config.EtfConfigProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * 每日数据更新服务实现
 */
@Slf4j
@Service
public class DailyDataUpdateServiceImpl implements DailyDataUpdateService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final EtfConfigProperties etfConfigProperties;

    @Autowired
    public DailyDataUpdateServiceImpl(EtfConfigProperties etfConfigProperties) {
        this.etfConfigProperties = etfConfigProperties;
    }

    @Override
    public UpdateResult updateDailyData(List<String> etfCodes) {
        if (!validateEtfCodes(etfCodes)) {
            return UpdateResult.failure("ETF代码列表为空");
        }

        String scriptPath = getPythonScriptPath();
        if (!validateScriptExists(scriptPath)) {
            return UpdateResult.failure("Python脚本不存在: " + scriptPath);
        }

        ProcessExecutionResult result = executePythonScript(scriptPath, etfCodes);
        return parseResult(result);
    }

    @Override
    public UpdateResult updateDailyDataWithConfig() {
        List<String> etfCodes = etfConfigProperties.getDailyUpdate().getCodes();

        if (etfCodes == null || etfCodes.isEmpty()) {
            String errorMsg = "未配置ETF代码列表，请在application.yml中配置etf.daily-update.codes";
            log.warn(errorMsg);
            return UpdateResult.failure(errorMsg);
        }

        log.info("使用配置的ETF代码执行每日数据更新: {}", etfCodes);
        return updateDailyData(etfCodes);
    }

    /**
     * 验证ETF代码列表
     */
    private boolean validateEtfCodes(List<String> etfCodes) {
        return etfCodes != null && !etfCodes.isEmpty();
    }

    /**
     * 验证Python脚本是否存在
     */
    private boolean validateScriptExists(String scriptPath) {
        File scriptFile = new File(scriptPath);
        return scriptFile.exists();
    }

    /**
     * 获取Python脚本路径
     */
    private String getPythonScriptPath() {
        String projectRoot = System.getProperty("user.dir");
        return projectRoot + File.separator + "etf-push" + File.separator +
                "src" + File.separator + "main" + File.separator +
                "python" + File.separator + "fetch_daily_etf_data.py";
    }

    /**
     * 执行Python脚本
     */
    private ProcessExecutionResult executePythonScript(String scriptPath, List<String> etfCodes) {
        List<String> command = buildPythonCommand(scriptPath, etfCodes);
        log.info("执行命令: {}", String.join(" ", command));

        try {
            Process process = startPythonProcess(command);
            String output = readProcessOutput(process);
            int exitCode = waitForProcess(process);

            log.info("Python脚本执行完成，退出码: {}", exitCode);
            return new ProcessExecutionResult(exitCode, output);
        } catch (Exception e) {
            log.error("执行Python脚本时发生异常", e);
            return new ProcessExecutionResult(-1, "");
        }
    }

    /**
     * 构建Python命令
     */
    private List<String> buildPythonCommand(String scriptPath, List<String> etfCodes) {
        List<String> command = new ArrayList<>();
        command.add("python");
        command.add(scriptPath);
        command.add(String.join(",", etfCodes));
        return command;
    }

    /**
     * 启动Python进程
     */
    private Process startPythonProcess(List<String> command) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        return processBuilder.start();
    }

    /**
     * 读取进程输出
     */
    private String readProcessOutput(Process process) throws Exception {
        StringBuilder output = new StringBuilder();
        String lastLine = "";

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                log.info("Python输出: {}", line);
                lastLine = line;
            }
        }

        return lastLine.trim();
    }

    /**
     * 等待进程结束
     */
    private int waitForProcess(Process process) throws Exception {
        return process.waitFor();
    }

    /**
     * 解析执行结果
     */
    private UpdateResult parseResult(ProcessExecutionResult result) {
        String resultJson = result.getOutput();

        if (result.getExitCode() == 0 && !resultJson.isEmpty()) {
            UpdateResult jsonResult = parseJsonResult(resultJson);
            if (jsonResult != null) {
                return jsonResult;
            }
        }

        return buildResultByExitCode(result.getExitCode(), resultJson);
    }

    /**
     * 解析JSON结果
     */
    private UpdateResult parseJsonResult(String resultJson) {
        try {
            JsonNode jsonNode = OBJECT_MAPPER.readTree(resultJson);

            if (!jsonNode.has("success")) {
                return null;
            }

            boolean success = jsonNode.get("success").asBoolean();
            String message = jsonNode.has("message") ? jsonNode.get("message").asText() : "";

            if (success) {
                return parseSuccessResult(jsonNode, message, resultJson);
            } else {
                return parseFailureResult(jsonNode, message);
            }
        } catch (Exception e) {
            log.warn("解析Python脚本返回结果失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析成功结果
     */
    private UpdateResult parseSuccessResult(JsonNode jsonNode, String message, String rawJson) {
        int successCount = jsonNode.has("successCount") ? jsonNode.get("successCount").asInt() : 0;
        int failCount = jsonNode.has("failCount") ? jsonNode.get("failCount").asInt() : 0;

        log.info("每日数据更新成功，成功: {}, 失败: {}", successCount, failCount);
        return UpdateResult.success(message, successCount, failCount, rawJson);
    }

    /**
     * 解析失败结果
     */
    private UpdateResult parseFailureResult(JsonNode jsonNode, String message) {
        String details = jsonNode.has("details") ? jsonNode.get("details").asText() : "";
        log.error("每日数据更新失败: {}", message);
        return UpdateResult.failure(message, details);
    }

    /**
     * 根据退出码构建结果
     */
    private UpdateResult buildResultByExitCode(int exitCode, String output) {
        if (exitCode == 0) {
            log.info("每日数据更新完成");
            return UpdateResult.success("每日数据更新完成");
        } else {
            log.error("每日数据更新失败，退出码: {}", exitCode);
            return UpdateResult.failure("Python脚本执行失败，退出码: " + exitCode, output);
        }
    }

    /**
     * 进程执行结果
     */
    private static class ProcessExecutionResult {
        private final int exitCode;
        private final String output;

        public ProcessExecutionResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }

        public int getExitCode() {
            return exitCode;
        }

        public String getOutput() {
            return output;
        }
    }
}
