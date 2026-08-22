package cn.bugstack.groupbuy.infrastructure.gateway;

import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 拼团回调 HTTP 网关服务
 * <p>
 * 阶段③ 简化实现：使用 java.net.HttpURLConnection 发起 POST application/json 请求，
 * 避免引入 okhttp 依赖。响应体原样返回给 TradePort 做 success/error 判定。
 */
@Slf4j
@Service
public class GroupBuyNotifyService {

    /** 连接超时（毫秒） */
    private static final int CONNECT_TIMEOUT = 3000;
    /** 读取超时（毫秒） */
    private static final int READ_TIMEOUT = 5000;

    /**
     * 发起 HTTP 回调
     *
     * @param apiUrl               回调地址
     * @param notifyRequestDTOJSON 请求体 JSON
     * @return 响应体字符串（业务方约定返回 success / error）
     */
    public String groupBuyNotify(String apiUrl, String notifyRequestDTOJSON) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(apiUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setUseCaches(false);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");

            // 写入请求体
            try (OutputStream os = connection.getOutputStream()) {
                if (null != notifyRequestDTOJSON) {
                    os.write(notifyRequestDTOJSON.getBytes(StandardCharsets.UTF_8));
                }
                os.flush();
            }

            // 读取响应
            int responseCode = connection.getResponseCode();
            boolean success = responseCode >= 200 && responseCode < 300;
            try (InputStream is = success ? connection.getInputStream() : connection.getErrorStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                String body = sb.toString();
                if (!success) {
                    log.warn("拼团回调 HTTP 接口返回非 2xx {} {} {}", apiUrl, responseCode, body);
                }
                return body;
            }
        } catch (Exception e) {
            log.error("拼团回调 HTTP 接口服务异常 {}", apiUrl, e);
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "拼团回调 HTTP 接口服务异常: " + e.getMessage(), e);
        } finally {
            if (null != connection) {
                connection.disconnect();
            }
        }
    }

}
