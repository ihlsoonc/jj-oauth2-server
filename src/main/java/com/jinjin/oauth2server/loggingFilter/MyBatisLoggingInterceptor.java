

package com.jinjin.oauth2server.loggingFilter;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.*;
import lombok.extern.slf4j.Slf4j;
import java.sql.Connection;
import java.util.Properties;

@Slf4j
@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})

/*
 * Mybais의 sql과 paramter를 로깅하여 디버깅 용도로 사용용
 */
public class MyBatisLoggingInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler handler = (StatementHandler) invocation.getTarget();
        String sql = handler.getBoundSql().getSql();
        Object parameterObject = handler.getBoundSql().getParameterObject();

        log.info("\n\nExecuting SQL: " + sql);
        log.info("\n\n-- Parameters: " + parameterObject + "\n");

        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // Custom properties (필요한 경우)
    }
}
