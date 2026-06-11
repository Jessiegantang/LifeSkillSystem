package com.dbex.LifeSkillSystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dbex.LifeSkillSystem.mapper")
public class LifeSkillSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(LifeSkillSystemApplication.class, args);
	}

}
