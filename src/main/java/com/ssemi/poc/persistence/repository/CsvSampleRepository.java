package com.ssemi.poc.persistence.repository;

import com.ssemi.poc.persistence.model.Sample;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * CSV 파일로 Sample 데이터를 영속 저장한다.
 * 파일 형식: id,name,avgProductionTimeMs,yield,stock
 */
public class CsvSampleRepository implements Repository<Sample, String> {

    private static final String HEADER = "id,name,avgProductionTimeMs,yield,stock";
    private final Path filePath;

    public CsvSampleRepository(String filePath) {
        this.filePath = Path.of(filePath);
        init();
    }

    private void init() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            if (!Files.exists(filePath)) {
                Files.writeString(filePath, HEADER + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new RuntimeException("파일 초기화 실패: " + filePath, e);
        }
    }

    @Override
    public Sample save(Sample sample) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            writer.write(toCsv(sample));
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("저장 실패", e);
        }
        return sample;
    }

    @Override
    public List<Sample> findAll() {
        try {
            return Files.readAllLines(filePath).stream()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(this::fromCsv)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("전체 조회 실패", e);
        }
    }

    @Override
    public Optional<Sample> findById(String id) {
        return findAll().stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    @Override
    public boolean update(Sample sample) {
        List<Sample> all = findAll();
        boolean found = all.stream().anyMatch(s -> s.getId().equals(sample.getId()));
        if (!found) return false;

        List<Sample> updated = all.stream()
                .map(s -> s.getId().equals(sample.getId()) ? sample : s)
                .collect(Collectors.toList());
        writeAll(updated);
        return true;
    }

    @Override
    public boolean deleteById(String id) {
        List<Sample> all = findAll();
        List<Sample> filtered = all.stream()
                .filter(s -> !s.getId().equals(id))
                .collect(Collectors.toList());
        if (filtered.size() == all.size()) return false;
        writeAll(filtered);
        return true;
    }

    private void writeAll(List<Sample> samples) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(HEADER);
            writer.newLine();
            for (Sample s : samples) {
                writer.write(toCsv(s));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("파일 쓰기 실패", e);
        }
    }

    private String toCsv(Sample s) {
        return String.join(",",
                s.getId(),
                s.getName(),
                String.valueOf(s.getAvgProductionTimeMs()),
                String.valueOf(s.getYield()),
                String.valueOf(s.getStock()));
    }

    private Sample fromCsv(String line) {
        String[] p = line.split(",");
        return new Sample(p[0], p[1], Long.parseLong(p[2]), Double.parseDouble(p[3]), Integer.parseInt(p[4]));
    }
}
