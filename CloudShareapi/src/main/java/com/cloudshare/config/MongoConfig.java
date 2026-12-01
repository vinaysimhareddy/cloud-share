//package com.cloudshare.config;
//
//import javax.net.ssl.SSLContext;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
//
//import com.mongodb.ConnectionString;
//import com.mongodb.MongoClientSettings;
//import com.mongodb.client.MongoClient;
//import com.mongodb.client.MongoClients;
//
//@Configuration
//public class MongoConfig extends AbstractMongoClientConfiguration {
//
//    @Value("${spring.mongodb.uri}")
//    private String connectionString;
//
//    @Override
//    protected String getDatabaseName() {
//        return "CloudShare";
//    }
//
//    @Override
//    @Bean
//    public MongoClient mongoClient() {
//        ConnectionString connString = new ConnectionString(connectionString);
//        
//        MongoClientSettings settings = MongoClientSettings.builder()
//            .applyConnectionString(connString)
//            .applyToSslSettings(builder -> {
//                try {
//                    SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
//                    sslContext.init(null, null, null);
//                    builder.enabled(true).context(sslContext).invalidHostNameAllowed(true);
//                } catch (Exception e) {
//                    builder.enabled(true).invalidHostNameAllowed(true);
//                }
//            })
//            .build();
//            
//        return MongoClients.create(settings);
//    }
//}
