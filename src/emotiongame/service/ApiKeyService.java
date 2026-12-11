/*
-- api 키를 로컬 파일(프로젝트 파일)에 저장하는 클래스
*/
package emotiongame.service;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ApiKeyService {

    // < api 키 저장 경로 >
    private static final Path FILE_PATH = Path.of(System.getProperty("user.dir"), "data", "config.properties");

    // < API 키를 파일에 저장하는 메소드 >
    public static void saveApiKey(String apiKey) throws IOException {
        Files.createDirectories(FILE_PATH.getParent());
        Properties properties = new Properties();

        properties.setProperty("apiKey", apiKey);

        try (OutputStream out = Files.newOutputStream(FILE_PATH)) {
            properties.store(out, "API Key Settings");
        }
    }
    // - FILE_PATH : AIEmotionJournal/data/config.properties
    // - FILE_PATH.getParent() : AIEmotionJournal/data -> 폴더 만들 위치
    // - proPerties : JAVA 설정값 만드는 클래스 ( Key : Value )
    // - OutputStream : 우항의 파일 경로와 연결해주는 스트림
    // - store : value 값 저장

    // < API 키를 파일에서 불러오는 함수 >
    public static String loadApiKey() throws IOException{
        if(!Files.exists(FILE_PATH)){
            return "";
        }

        Properties properties = new Properties();

        try (InputStream in = Files.newInputStream(FILE_PATH)) {
            properties.load(in);
        }

        return properties.getProperty("apiKey", "");
    }
    // - getProperty : 특정 키 (apiKey)에서 value값을 가지고 옴

    // < API 키 삭제 메소드 >
    public static void deleteApiKey() throws IOException {
        Files.deleteIfExists(FILE_PATH);
    }
}
