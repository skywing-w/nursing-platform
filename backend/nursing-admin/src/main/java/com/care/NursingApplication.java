package com.care;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 应用启动类
 *
 * @author wwty
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class NursingApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(NursingApplication.class, args);
        System.out.println("护理管理平台启动成功");
    }
}
