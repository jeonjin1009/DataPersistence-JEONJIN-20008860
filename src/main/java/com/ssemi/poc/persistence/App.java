package com.ssemi.poc.persistence;

import com.ssemi.poc.persistence.model.Sample;
import com.ssemi.poc.persistence.repository.CsvSampleRepository;

import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        String dataDir = args.length > 0 ? args[0] : "./DataPersistence/data";
        String filePath = dataDir + "/samples.csv";
        CsvSampleRepository repo = new CsvSampleRepository(filePath);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== 데이터 영속성 PoC (CSV CRUD) ===");
        System.out.println("데이터 파일: " + filePath);

        while (true) {
            System.out.println("\n1. 시료 추가 (Create)");
            System.out.println("2. 전체 조회 (Read All)");
            System.out.println("3. ID 조회 (Read One)");
            System.out.println("4. 수정    (Update)");
            System.out.println("5. 삭제    (Delete)");
            System.out.println("0. 종료");
            System.out.print("선택: ");

            String input = scanner.nextLine().trim();
            try {
                switch (input) {
                    case "1" -> {
                        System.out.print("ID: ");               String id    = scanner.nextLine().trim();
                        System.out.print("이름: ");              String name  = scanner.nextLine().trim();
                        System.out.print("평균 생산시간(ms): ");   long time    = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("수율 (0.0~1.0): ");    double yield = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("재고: ");              int stock    = Integer.parseInt(scanner.nextLine().trim());
                        repo.save(new Sample(id, name, time, yield, stock));
                        System.out.println("저장 완료.");
                    }
                    case "2" -> {
                        List<Sample> all = repo.findAll();
                        if (all.isEmpty()) { System.out.println("데이터가 없습니다."); break; }
                        all.forEach(System.out::println);
                    }
                    case "3" -> {
                        System.out.print("조회할 ID: ");
                        String id = scanner.nextLine().trim();
                        repo.findById(id).ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("없는 ID입니다."));
                    }
                    case "4" -> {
                        System.out.print("수정할 ID: ");          String id    = scanner.nextLine().trim();
                        System.out.print("새 이름: ");             String name  = scanner.nextLine().trim();
                        System.out.print("새 평균 생산시간(ms): "); long time    = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("새 수율: ");             double yield = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("새 재고: ");             int stock    = Integer.parseInt(scanner.nextLine().trim());
                        boolean ok = repo.update(new Sample(id, name, time, yield, stock));
                        System.out.println(ok ? "수정 완료." : "ID를 찾을 수 없습니다.");
                    }
                    case "5" -> {
                        System.out.print("삭제할 ID: ");
                        String id = scanner.nextLine().trim();
                        System.out.println(repo.deleteById(id) ? "삭제 완료." : "ID를 찾을 수 없습니다.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("잘못된 선택입니다.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[오류] 숫자 형식이 잘못되었습니다.");
            }
        }
    }
}
