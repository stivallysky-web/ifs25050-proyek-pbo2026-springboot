package org.delcom.ifs25050springbootsopanchat;

import org.delcom.ifs25050springbootsopanchat.adapter.ai.InMemorySopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.adapter.ai.OpenAiSopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {

    @Autowired
    private AppConfig appConfig;

    @Autowired
    private ApplicationRunner seedDataRunner;

    @Test
    void contextLoadsAndAllAppConfigBranchesWork() throws Exception {
        assertNotNull(appConfig);
        AppConfig rawConfig = new AppConfig();
        assertInstanceOf(InMemorySopanChatAiService.class, rawConfig.sopanChatAiService(null, null, "m"));
        assertInstanceOf(InMemorySopanChatAiService.class, rawConfig.sopanChatAiService("", "k", "m"));
        assertInstanceOf(InMemorySopanChatAiService.class, rawConfig.sopanChatAiService("https://x", null, "m"));
        assertInstanceOf(InMemorySopanChatAiService.class, rawConfig.sopanChatAiService("https://x", "", "m"));
        assertInstanceOf(OpenAiSopanChatAiService.class, rawConfig.sopanChatAiService("https://x", "sk", "m"));

        // Second run hits non-empty listByUser branch
        seedDataRunner.run(null);

        // Cover App.main with random web port
        App.main(new String[]{"--spring.profiles.active=test", "--server.port=0"});
    }

    @Test
    void testDotEnvLoaderAllBranches(@TempDir Path tempDir) throws Exception {
        DotEnv.load(tempDir.resolve("missing.env"));

        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "# komentar\n\nSOPANCHAT_TEST_KEY=hello_world\n=no_key\nINVALID_LINE\n");
        DotEnv.load(envFile);
        assertEquals("hello_world", System.getProperty("SOPANCHAT_TEST_KEY"));

        // Already set in System properties -> should not overwrite
        System.setProperty("SOPANCHAT_TEST_KEY", "existing");
        DotEnv.load(envFile);
        assertEquals("existing", System.getProperty("SOPANCHAT_TEST_KEY"));
        System.clearProperty("SOPANCHAT_TEST_KEY");

        // Existing env var -> should not overwrite
        String pathKey = System.getenv("PATH") != null ? "PATH" : "Path";
        Path envWithSys = tempDir.resolve(".env2");
        Files.writeString(envWithSys, pathKey + "=override\n");
        DotEnv.load(envWithSys);
        assertNull(System.getProperty(pathKey));

        // Directory passed as file -> IOException
        assertThrows(IllegalStateException.class, () -> DotEnv.load(tempDir));
    }
}