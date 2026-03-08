package com.fanlab.push.infrastructure.client;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SinaFinanceClient {

    private static final String BASE_URL = "https://hq.sinajs.cn/list=";
    private static final int FIELD_COUNT = 32;

    private static final Map<String, String> ETF_CODE_MAP = new ConcurrentHashMap<>();

    static {
        ETF_CODE_MAP.put("510300", "sh510300");
        ETF_CODE_MAP.put("510500", "sh510500");
        ETF_CODE_MAP.put("513500", "sh513500");
        ETF_CODE_MAP.put("159941", "sz159941");
    }

    /**
     * 从新浪财经获取ETF交易数据
     */
    public String fetchEtfData(String code) throws IOException {
        String sinaCode = getSinaCode(code);
        HttpURLConnection connection = createConnection(sinaCode);

        try {
            return readResponse(connection);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * 解析新浪财经返回的数据
     */
    public Map<String, String> parseEtfData(String data) {
        String dataPart = extractDataPart(data);
        if (dataPart == null) {
            return new ConcurrentHashMap<>();
        }

        return parseDataFields(dataPart);
    }

    /**
     * 获取新浪代码
     */
    private String getSinaCode(String code) {
        String sinaCode = ETF_CODE_MAP.get(code);
        if (sinaCode == null) {
            throw new IllegalArgumentException("Invalid ETF code: " + code);
        }
        return sinaCode;
    }

    /**
     * 创建HTTP连接
     */
    private HttpURLConnection createConnection(String sinaCode) throws IOException {
        URL url = new URL(BASE_URL + sinaCode);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        connection.setRequestProperty("Referer", "https://finance.sina.com.cn/");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        return connection;
    }

    /**
     * 读取HTTP响应
     */
    private String readResponse(HttpURLConnection connection) throws IOException {
        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP error code: " + responseCode);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "GBK"))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    /**
     * 提取数据部分
     */
    private String extractDataPart(String data) {
        int startIndex = data.indexOf('"');
        int endIndex = data.lastIndexOf('"');

        if (startIndex != -1 && endIndex != -1) {
            return data.substring(startIndex + 1, endIndex);
        }
        return null;
    }

    /**
     * 解析数据字段
     */
    private Map<String, String> parseDataFields(String dataPart) {
        Map<String, String> result = new ConcurrentHashMap<>();
        String[] fields = dataPart.split(",");

        if (fields.length >= FIELD_COUNT) {
            putField(result, "fundName", fields[0]);
            putField(result, "openPrice", fields[1]);
            putField(result, "prevClose", fields[2]);
            putField(result, "currentPrice", fields[3]);
            putField(result, "highPrice", fields[4]);
            putField(result, "lowPrice", fields[5]);
            putField(result, "volume", fields[8]);
            putField(result, "amount", fields[9]);
            putField(result, "buy1Volume", fields[10]);
            putField(result, "buy1Price", fields[11]);
            putField(result, "sell1Volume", fields[16]);
            putField(result, "sell1Price", fields[17]);
            putField(result, "tradeDate", fields[30]);
            putField(result, "tradeTime", fields[31]);
        }

        return result;
    }

    /**
     * 放置字段（辅助方法）
     */
    private void putField(Map<String, String> result, String key, String value) {
        result.put(key, value);
    }
}
