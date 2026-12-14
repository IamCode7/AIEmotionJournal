package emotiongame.service;
import java.util.*;

public class CharacterService {

    // < 감정 이름을 영어로 변환 >
    private static String toEnglishEmotion(String emotion) {
        switch (emotion) {
            case "기쁨":
                return "joy";
            case "슬픔":
                return "sadness";
            case "분노":
                return "anger";
            case "불안":
                return "anxiety";
            case "평온":
                return "calm";
            default:
                throw new IllegalArgumentException("잘못된 감정");
        }
    }

    // < 전체 감정 리스트로 이미지 경로 계산 >
    public static String getCharacterPath(List<String> emotions) {
        return getCharacterPath(emotions, null);
    }

    // < 감정 리스트를 이용한 이미지 경로 계산 >
    public static String getCharacterPath(List<String> emotions, String emotion) {

        String[] emotionOrder = {
            "기쁨", "슬픔", "분노", "불안", "평온"
        };

        String fileName = "";

        for (String t : emotionOrder) {
            int count = 0;

            for (String e : emotions) {
                if (t.equals(e)) {
                    count++;
                }
            }

            // < 현재 분석된 감정도 개수에 포함 >
            if (t.equals(emotion)) {
                count++;
            }

            for (int i = 0; i < count; i++) {
                if (!fileName.isEmpty()) {
                    fileName += "_";
                }
                fileName += toEnglishEmotion(t);
            }
        }

        fileName += ".png";
        int stage = emotions.size();
        if (emotion != null) {
            stage++;
        }
        String folder;

        switch (stage) {
            case 1:
                folder = "baby";
                break;
            case 2:
                folder = "growth";
                break;
            case 3:
                folder = "adult";
                break;
            default:
                throw new IllegalStateException("잘못된 성장 단계입니다.");
        }
        return "/images/" + folder + "/" + fileName;
    }
    // - 5개의 감정을 앞에서 부터 차례로 내 일기의 감정들과 비교
    // - 예를 들어 기쁨이란 감정이 두번 저장되어있으면 count = 2
    // - 총 감정 횟수가 같지만 순서가 다른 경우 파일 이름을 동일하게 하기 위해 구현
    // - evolveCharacter() (감정 등장 횟수 계산) -> toEnglishEmotion() (한글 감정 영어로) -> evolveCharacter() : 파일명 완성
    // - stage : emotions에 저장된 감정의 개수 마다 사용자의 대답 횟수를 구함
    // - foler 경로를 구하고 -> folder 경로와 fileName으로 imagePath를 구하고 -> 이미지를 바꿈

    // < 성장 단계별 전체 이미지 경로 생성 >
    public static List<String> getStagePaths(int stage) {

        String[] emotions = {
            "기쁨", "슬픔", "분노", "불안", "평온"
        };

        List<String> paths = new ArrayList<>();

        for (int i = 0; i < emotions.length; i++) {

            if (stage == 1) {
                paths.add(getCharacterPath(
                        List.of(emotions[i])));
            }

            for (int j = i; j < emotions.length; j++) {

                if (stage == 2) {
                    paths.add(getCharacterPath(
                            List.of(emotions[i], emotions[j])));
                }

                for (int k = j; k < emotions.length; k++) {

                    if (stage == 3) {
                        paths.add(getCharacterPath(
                                List.of(emotions[i], emotions[j], emotions[k])));
                    }
                }
            }
        }

        return paths;
    }
}