package cn.lwl.mq.config;

/**
 * {@code @Author:}: Jagten.
 * {@code @Date:}: 2026/12/22 - 12 - 22 - 0:36.
 * {@code @Description:}:
 */
public interface MqCommonConfig {

        // 接口默认 public static final
        String  TTL_DIRECT_EXCHANGE = "ttldirectExchange";

        String TTL_DIRECT_QUEUE = "ttldirectQueue";

        String TTL_DIRECT_ROUTINGKEY = "ttl_direct_routingkey";

}
