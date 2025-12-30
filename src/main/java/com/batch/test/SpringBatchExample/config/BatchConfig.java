package com.batch.test.SpringBatchExample.config;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import com.batch.test.SpringBatchExample.model.Product;

@Configuration
public class BatchConfig {

    @Bean
    Job jobBean(JobRepository jobRepository,
             JobCompletionNotificationImpl jobNotificationImpl,
             Step step) {
    	
		return new JobBuilder("job", jobRepository)
				.listener(jobNotificationImpl)
				.start(step)
				.build();
	}

    @Bean
    Step stepBean(JobRepository jobRepository,
               DataSourceTransactionManager transactionManager,
               ItemReader<Product> reader,
               ItemProcessor<Product, Product> processor,
               ItemWriter<Product> writer) {
    	
		return new StepBuilder("Step job", jobRepository)
					.<Product, Product>chunk(5, transactionManager)
					.reader(reader)
					.processor(processor)
					.writer(writer)
					.build();
					
	}

    @Bean
    ItemReader<Product> reader() {
    	
		return new FlatFileItemReaderBuilder<Product>()
				.name("itemReader")
				.resource(new ClassPathResource("data.csv"))
				.delimited()
				.names("productId", "title", "description","price","discount")
				.targetType(Product.class)
				.build();
	}

    @Bean
    ItemProcessor<Product, Product> processor() {
		return new CustomItemProcessor();
	}

    @Bean
    ItemWriter<Product> itemWriter(DataSource dataSource) {
    	
		return new JdbcBatchItemWriterBuilder<Product>()
				//.sql("insert into products (product_id, title, description, price, discount, discounted_price) values (:productId, :title, :description, :price, :discount :discountedPrice)")
				.sql("insert into products (product_id, title, description) values (:productId, :title, :description)")
				.dataSource(dataSource)
				.beanMapped()
				.build();
	}

}
