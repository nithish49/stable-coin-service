package com.example.stablecoin;

import com.hedera.hashgraph.sdk.Client;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.AccountId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HederaConfig {

    @Value("${hedera.operator.id}")
    private String operatorId;

    @Value("${hedera.operator.key}")
    private String operatorKey;

    @Value("${hedera.network}")
    private String network;

    @Bean
    public Client hederaClient() {
        Client client = network.equalsIgnoreCase("mainnet") ? Client.forMainnet() : Client.forTestnet();
        client.setOperator(AccountId.fromString(operatorId), PrivateKey.fromString(operatorKey));
        return client;
    }
}
