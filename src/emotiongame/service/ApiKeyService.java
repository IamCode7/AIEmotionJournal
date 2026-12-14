/**
-- api 키를 로컬 파일(프로젝트 파일)에 저장하는 클래스
*/
package emotiongame.service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class ApiKeyService {

    // < api 키 저장 경로 >
    private static final Path DATA_DIR = Path.of(
            System.getProperty("user.dir"), "data", "user-data");

    // < 사용자별 API 키 저장 경로 가져오기 >
    private static Path getFilePath(String userId) {

        // < 사용자 ID 확인 >
        if (userId == null || !userId.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException("로그인 한 계정이 필요합니다.");
        }

        // < 사용자 ID를 16진수 문자열로 변환 >
        String folderName = HexFormat.of().formatHex(
                userId.getBytes(StandardCharsets.UTF_8));

        // < 사용자별 API 키 파일 경로 반환 >
        return DATA_DIR.resolve(folderName).resolve("config.properties");
    }
    // - resolve : 기존 경로에 새로운 경로를 연결
    // - HexFormat : 사용자 ID를 16진수 문자열로 변환
    // - 기존 일기 및 컬렉션과 동일한 사용자 폴더 사용

    // < API 키를 파일에 저장하는 메소드 >
    public static void saveApiKey(String userId, String apiKey) throws IOException {

        // < 현재 사용자의 API 키 저장 경로 가져오기 >
        Path FILE_PATH = getFilePath(userId);

        Files.createDirectories(FILE_PATH.getParent());
        Properties properties = new Properties();

        properties.setProperty("apiKey", apiKey);

        try (OutputStream out = Files.newOutputStream(FILE_PATH)) {
            properties.store(out, "API Key Settings");
        }
    }
    // - FILE_PATH : AIEmotionJournal/data/user-data/사용자폴더/config.properties
    // - FILE_PATH.getParent() : 사용자 폴더 -> 폴더 만들 위치
    // - proPerties : JAVA 설정값 만드는 클래스 ( Key : Value )
    // - OutputStream : 우항의 파일 경로와 연결해주는 스트림
    // - store : value 값 저장

    // < API 키를 파일에서 불러오는 함수 >
    public static String loadApiKey(String userId) throws IOException {

        // < 현재 사용자의 API 키 저장 경로 가져오기 >
        Path FILE_PATH = getFilePath(userId);
        if (!Files.exists(FILE_PATH)) return "";
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(FILE_PATH)) {
            properties.load(in);
        }
        return properties.getProperty("apiKey", "");
    }
    // - getProperty : 특정 키 (apiKey)에서 value값을 가지고 옴

    // < API 키 삭제 메소드 >
    public static void deleteApiKey(String userId) throws IOException {

        // < 현재 사용자의 API 키 저장 경로 가져오기 >
        Path FILE_PATH = getFilePath(userId);

        Files.deleteIfExists(FILE_PATH);
    }
}