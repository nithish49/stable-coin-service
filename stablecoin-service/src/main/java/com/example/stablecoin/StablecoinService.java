package com.example.stablecoin;

import com.hedera.hashgraph.sdk.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class StablecoinService {

    private final Client client;
    private final TokenId tokenId;
    private final PrivateKey supplyKey;

    public StablecoinService(
            Client client,
            @Value("${hedera.token.id}") String token,
            @Value("${hedera.supply.key}") String supplyKeyString) {

        this.client = client;
        this.tokenId = TokenId.fromString(token);
        this.supplyKey = PrivateKey.fromString(supplyKeyString);
    }

    public String mintTo(String accountId, long amount) throws Exception {
        AccountId target = AccountId.fromString(accountId);

        try {
            new TokenAssociateTransaction()
                    .setAccountId(target)
                    .setTokenIds(Collections.singletonList(tokenId))
                    .freezeWith(client)
                    .sign(supplyKey)
                    .execute(client)
                    .getReceipt(client);
        } catch (Exception ignored) { }

        TransactionResponse tx = new TokenMintTransaction()
                .setTokenId(tokenId)
                .setAmount(amount)
                .freezeWith(client)
                .sign(supplyKey)
                .execute(client);

        return tx.getReceipt(client).status.toString();
    }

    public String burn(String accountId, long amount) throws Exception {
        TransactionResponse tx = new TokenBurnTransaction()
                .setTokenId(tokenId)
                .setAmount(amount)
                .freezeWith(client)
                .sign(supplyKey)
                .execute(client);

        return tx.getReceipt(client).status.toString();
    }

    public long getBalance(String accountId) throws Exception {
        AccountBalance balance = new AccountBalanceQuery()
                .setAccountId(AccountId.fromString(accountId))
                .execute(client);

        return balance.tokens.getOrDefault(tokenId, 0L);
    }
}
