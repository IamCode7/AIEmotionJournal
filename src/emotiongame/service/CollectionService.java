package emotiongame.service;

import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import java.nio.file.Files;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;


// < 컬렉션 코드 저장 >
public class CollectionService {

    private final Path dataDir = Path.of(
        System.getProperty("user.dir"),
        "data",
        "user-data"
    );

    // < 도감 파일 경로 계산 >
    private Path getCollectionFile(String userId) {

        if (userId == null || !userId.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException("로그인 한 계정이 필요합니다.");
        }
        String folderName = HexFormat.of().formatHex(userId.getBytes(StandardCharsets.UTF_8));
        return dataDir.resolve(folderName).resolve("collection.properties");
    }
    // - GmaePanel, collectionPanel -> loadCollection -> ID -> getCollectionFile

    // < 컬렉션 데이터 불러오기 > 
    public Properties loadCollection(String userId) throws IOException {
        Path collectionFile = getCollectionFile(userId);
        Properties collection = new Properties();
        if (Files.notExists(collectionFile)) {
            return collection;
        }
        try (InputStream in = Files.newInputStream(collectionFile)) {
            collection.load(in);
        }
        return collection;
    }

    // < 최초 획득 캐릭터 저장 >
    public boolean unlockCharacter(String userId, String imagePath) throws IOException {

        Path collectionFile = getCollectionFile(userId);
        Properties collection = loadCollection(userId);
        // 중복 획득 검사
        if (collection.containsKey(imagePath)) {
            return false;
        }
        // 최초 획득 시간 저장
        collection.setProperty(imagePath, LocalDateTime.now().toString());
        // 사용자 데이터 폴더 생성
        Files.createDirectories(collectionFile.getParent());
        // 컬렉션 파일 저장
        try (OutputStream out = Files.newOutputStream(collectionFile)) {
            collection.store(out, "Character Collection");
        }
        return true;
    }
    // - GamePanel -> unlockcharacter <- getCollectionFile -> 처음이면 저장 -> collectionPanel card.setIcon

}