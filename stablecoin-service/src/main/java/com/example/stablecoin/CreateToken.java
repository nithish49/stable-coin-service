package com.example.stablecoin;

import com.hedera.hashgraph.sdk.*;
import java.util.Objects;

public class CreateToken {
    public static void main(String[] args) throws Exception {

        // Load operator credentials
        String operatorId = System.getenv("OPERATOR_ID");
        String operatorKey = System.getenv("OPERATOR_KEY");

        if (Objects.isNull(operatorId) || Objects.isNull(operatorKey)) {
            System.err.println("❌ ERROR: Set OPERATOR_ID and OPERATOR_KEY env variables");
            System.exit(1);
        }

        // Setup Hedera Client
        Client client = Client.forTestnet();
        PrivateKey opPrivateKey = PrivateKey.fromString(operatorKey);
        AccountId opAccountId = AccountId.fromString(operatorId);

        client.setOperator(opAccountId, opPrivateKey);

        System.out.println("✔ Operator ID: " + operatorId);
        System.out.println("✔ Operator Public Key: " + opPrivateKey.getPublicKey());

        // Generate Supply Key (this signs mint/burn)
        PrivateKey supplyKey = PrivateKey.generateED25519();
        PublicKey supplyPubKey = supplyKey.getPublicKey();

        System.out.println("\n🔑 SUPPLY PRIVATE KEY (SAVE THIS!!!): " + supplyKey);
        System.out.println("🔑 SUPPLY PUBLIC KEY: " + supplyPubKey);

        // Create token
        TokenCreateTransaction tx = new TokenCreateTransaction()
                .setTokenName("USD Stablecoin")
                .setTokenSymbol("USDS")
                .setDecimals(2)
                .setInitialSupply(0)
                .setTreasuryAccountId(opAccountId)        // Treasury is Operator
                .setAdminKey(opPrivateKey.getPublicKey()) // Admin = Operator Public Key
                .setSupplyKey(supplyPubKey)               // Mint/Burn Key
                .freezeWith(client);

        // MUST sign by adminKey (Operator)
        TransactionResponse submit = tx.sign(opPrivateKey).execute(client);

        // Retrieve receipt
        TransactionReceipt receipt = submit.getReceipt(client);

        TokenId tokenId = receipt.tokenId;

        System.out.println("\n🎉 TOKEN CREATED SUCCESSFULLY!");
        System.out.println("🆔 TOKEN ID: " + tokenId);
        System.out.println("🔑 SUPPLY PRIVATE KEY (SAVE FOR MINT/BURN!): " + supplyKey);
        System.out.println("🔑 SUPPLY PUBLIC KEY: " + supplyPubKey);
        System.out.println("🔑 ADMIN PUBLIC KEY: " + opPrivateKey.getPublicKey());
    }
}
