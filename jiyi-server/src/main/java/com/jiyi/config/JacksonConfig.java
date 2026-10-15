package com.jiyi.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 把包装类型 Long 统一序列化成字符串。
 * 原因是前端 js 的 number 只有 53 位精度，主键一旦变大就会丢尾数，
 * 所以接口里的 id 全部按字符串给前端。
 * 注意这里只处理 Long.class，基本类型 long 不动，分页的 total/size 还是数字。
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longToStringCustomizer() {
        return builder -> builder.serializerByType(Long.class, ToStringSerializer.instance);
    }
}
