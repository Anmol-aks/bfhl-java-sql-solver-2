package org.example;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

@Component
public class StartupRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(StartupRunner.class);

    private final CandidateProperties candidate;
    private final AppProperties appProps;
    private final HiringClient client;
    private final SqlSolver solver;
    private final EndpointsProperties endpoints;

    public StartupRunner(CandidateProperties candidate, AppProperties appProps, HiringClient client,
                         SqlSolver solver, EndpointsProperties endpoints) {
        this.candidate = candidate;
        this.appProps = appProps;
        this.client = client;
        this.solver = solver;
        this.endpoints = endpoints;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Starting BFHL flow for {} ({})", candidate.getName(), candidate.getRegNo());

        // 1) Generate webhook + access token
        GenerateWebhookResponse resp = client
                .generateWebhook(new GenerateWebhookRequest(candidate.getName(), candidate.getRegNo(), candidate.getEmail()))
                .block();

        if (resp == null) {
            throw new IllegalStateException("generateWebhook returned null");
        }
        log.info("Received webhook: {}", resp.webhook());
        log.info("Received accessToken (JWT): {}", mask(resp.accessToken()));

        // 2) Decide question based on regNo last two digits
        String last2 = lastTwoDigits(candidate.getRegNo());
        boolean isOdd = isOdd(last2);
        log.info("Last two digits: {} -> {} -> Question {}", last2, (isOdd ? "odd" : "even"), (isOdd ? "1" : "2"));

        String finalQuery;
        if (isOdd) {
            finalQuery = solver.solveForQuestion1(appProps.getSqlDialect());
        } else {
            finalQuery = solver.solveForQuestion2(appProps.getSqlDialect());
        }
        log.debug("Final query prepared:\n{}", finalQuery);

        // 3) Persist finalQuery to file
        Path outDir = Path.of(appProps.getOutputDir() == null ? "./data" : appProps.getOutputDir());
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("finalQuery-" + LocalDate.now() + ".sql");
        Files.writeString(outFile, finalQuery);
        log.info("Saved final query to {}", outFile.toAbsolutePath());

        // 4) Submit to webhook with JWT
        String submitResponse = client.submitFinalQuery(resp.webhook(), resp.accessToken(), finalQuery).block();
        log.info("Webhook submission response: {}", submitResponse);
    }

    private String lastTwoDigits(String regNo) {
        if (regNo == null) return "00";
        String digits = regNo.replaceAll("[^0-9]", "");
        if (digits.length() >= 2) {
            return digits.substring(digits.length() - 2);
        } else if (digits.length() == 1) {
            return "0" + digits;
        } else {
            return "00";
        }
    }

    private boolean isOdd(String last2) {
        try {
            int n = Integer.parseInt(last2);
            return (n % 2) == 1;
        } catch (NumberFormatException e) {
            return false; // default to even when unknown
        }
    }

    private String mask(String token) {
        if (token == null || token.length() < 8) return "********";
        return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
    }
}
