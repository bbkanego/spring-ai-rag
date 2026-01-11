package com.seerworks.ai.rag.configuration;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;

import javax.sql.DataSource;

import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;
import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType.HNSW;

@Configuration
@EnableAsync
@Profile("gemma")
public class RagConfiguration {

    @Value("classpath:documents/Llama_3_technical_report.pdf")
    private Resource resource;

    @Primary
    @Bean("seerWorksJdbcTemplate")
    public JdbcTemplate seerWorksJdbcTemplate(@Qualifier("seerWorksDataSource") DataSource sqlRagDataSource) {
        return new JdbcTemplate(sqlRagDataSource);
    }

    @Bean
    public TikaDocumentReader tikaDocumentReader() {
        return new TikaDocumentReader(resource);
    }

    @Bean
    public TokenTextSplitter tokenTextSplitter() {
        // Defaults: chunkSize=800, minChunkSizeChars=350
        // Or customized: TokenTextSplitter(1000, 400) for 1000-token chunks, 400-char min
//        return new TokenTextSplitter(400, 350, 5,
//                10000, true);
        return new TokenTextSplitter();
    }

    /**
     * We are not using the pgvector store spring boot starter and thus we are setting up the vector store manually.
     * We need to set up the Vector store manually since we have 2 PG data sources.
     * https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html#_manual_configuration
     * @param jdbcTemplate
     * @param embeddingModel
     * @return
     */
    @Bean("seerWorksVectorStore")
    public VectorStore vectorStore(@Qualifier("seerWorksJdbcTemplate") JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .dimensions(768)                    // Optional: defaults to model dimensions or 1536
                .distanceType(COSINE_DISTANCE)       // Optional: defaults to COSINE_DISTANCE
                .indexType(HNSW)                     // Optional: defaults to HNSW
                //.initializeSchema(true)              // Optional: defaults to false
                .schemaName("seerworks")                // Optional: defaults to "public"
                .vectorTableName("vector_store")     // Optional: defaults to "vector_store"
                .maxDocumentBatchSize(10000)         // Optional: defaults to 10000
                .build();
    }
}
