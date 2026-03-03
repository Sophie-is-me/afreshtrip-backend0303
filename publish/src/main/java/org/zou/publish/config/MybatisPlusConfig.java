package org.zou.publish.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {
    @Value("${sqltype}")
    private    String SQLTYPE  ;
	 /**
     * 新的分页插件,一缓和二缓遵循mybatis的规则,
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        DbType bdType = null;
        // 修改数据库属性 Zoubuqing9999
        if(SQLTYPE.equals("ORACLE")){
            bdType = DbType.ORACLE;
        } else if (SQLTYPE.equals("PGSQL")) {
            bdType = DbType.POSTGRE_SQL;
        } else if (SQLTYPE.equals("MYSQL")) {
            bdType = DbType.MYSQL;
        } else if(SQLTYPE.equals("SQLSERVER")){
            bdType = DbType.SQL_SERVER;
        }else {
            bdType = DbType.POSTGRE_SQL;
        }
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(bdType));

        return interceptor;
    }

    @Bean
    public SqlRunner sqlRunner(){
        return new SqlRunner();
    }
}
