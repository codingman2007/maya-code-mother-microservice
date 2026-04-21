package com.ai.mayacodemother.generator;

import cn.hutool.core.lang.Dict;
import cn.hutool.setting.yaml.YamlUtil;
import com.mybatisflex.codegen.Generator;
import com.mybatisflex.codegen.config.GlobalConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.swing.*;
import java.util.Map;

/**
 * MyBatis代码生成器类
 * 用于根据数据库表结构自动生成MyBatis相关的代码，包括实体类、Mapper接口等
 */
public class MybatisCodeGenerator {

    private static final String[] TABLE_NAMES = {"chat_history"};

    /**
     * 程序入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 获取数据元数据
        Dict dict = YamlUtil.loadByPath("application.yml");
        Map<String , Object> dataSourceConfig = dict.getByPath("spring.datasource");
        String url = String.valueOf(dataSourceConfig.get("url"));
        String username = String.valueOf(dataSourceConfig.get("username"));
        String password = String.valueOf(dataSourceConfig.get("password"));
        //配置数据源
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        //创建配置内容，两种风格都可以。
        GlobalConfig globalConfig = createGlobalConfig();

        //通过 datasource 和 globalConfig 创建代码生成器
        Generator generator = new Generator(dataSource, globalConfig);

        //生成代码
        generator.generate();
    }

    /**
     * 创建全局配置
     * @return 全局配置对象
     */
    public static GlobalConfig createGlobalConfig() {
        //创建配置内容
        GlobalConfig globalConfig = new GlobalConfig();

        //设置生成代码的根包 ， 这里放在临时目录下
        globalConfig.getPackageConfig()
                .setBasePackage("com.ai.mayacodemother.generator");

        //设置表前缀和只生成哪些表，setGenerateTable 未配置时，生成所有表
        globalConfig.getStrategyConfig()
                .setGenerateTable(TABLE_NAMES)
                // 设置逻辑删除字段
                .setLogicDeleteColumn("isDelete");

        //设置生成 entity 并启用 Lombok
        globalConfig.enableEntity()
                .setWithLombok(true)
                .setJdkVersion(21);

        //设置生成 mapper
        globalConfig.enableMapper();

        //设置生成 mapper xml
        globalConfig.enableMapperXml();

        // 生成Service
        globalConfig.enableService();
        globalConfig.enableServiceImpl();

        // 生成Controller
        globalConfig.enableController();

        //设置生成注释
        globalConfig.getJavadocConfig()
                .setAuthor("小曾")
                .setSince("");
        return globalConfig;
    }
}