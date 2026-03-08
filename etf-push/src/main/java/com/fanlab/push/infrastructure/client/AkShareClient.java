package com.fanlab.push.infrastructure.client;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AkShareClient {

    private static final Map<String, String> INDEX_MAP = new ConcurrentHashMap<>();

    static {
        INDEX_MAP.put("510300", "沪深300");
        INDEX_MAP.put("510500", "中证500");
    }

    /**
     * 获取ETF对应的指数PE数据
     */
    public Double fetchPeData(String code) {
        String indexName = getIndexName(code);
        if (indexName == null) {
            return null;
        }

        File tempFile = createTempPythonScript();
        if (tempFile == null) {
            return null;
        }

        return executePeScript(tempFile, indexName);
    }

    /**
     * 获取指数名称
     */
    private String getIndexName(String code) {
        return INDEX_MAP.get(code);
    }

    /**
     * 创建临时Python脚本
     */
    private File createTempPythonScript() {
        try {
            File tempFile = File.createTempFile("akshare", ".py");
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(getPePythonScript());
            }
            return tempFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取PE查询的Python脚本
     */
    private String getPePythonScript() {
        return """
                import akshare as ak

                def get_pe_data(index_name):
                    try:
                        pe_data = ak.stock_index_pe_lg(symbol=index_name)
                        if not pe_data.empty:
                            if '滚动市盈率' in pe_data.columns:
                                latest_pe = pe_data['滚动市盈率'].iloc[-1]
                                print(latest_pe)
                                return
                    except Exception as e:
                        print('Error:', e)
                    print('None')

                if __name__ == '__main__':
                    import sys
                    if len(sys.argv) > 1:
                        get_pe_data(sys.argv[1])
                """;
    }

    /**
     * 执行PE查询脚本
     */
    private Double executePeScript(File scriptFile, String indexName) {
        try {
            Process process = startPythonProcess(scriptFile, indexName);
            String output = readProcessOutput(process);
            process.waitFor();
            return parsePeOutput(output);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 启动Python进程
     */
    private Process startPythonProcess(File scriptFile, String indexName) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptFile.getAbsolutePath(), indexName);
        processBuilder.redirectErrorStream(true);
        return processBuilder.start();
    }

    /**
     * 读取进程输出
     */
    private String readProcessOutput(Process process) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            return reader.readLine();
        }
    }

    /**
     * 解析PE输出
     */
    private Double parsePeOutput(String output) {
        if (output != null && !output.equals("None") && !output.startsWith("Error:")) {
            try {
                return Double.parseDouble(output);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
