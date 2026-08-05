package ru.netology.monitoring;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class MemoryPressureService {

    private final List<byte[]> retainedBlocks = new ArrayList<>();
    private final long targetBytes;
    private final int chunkSizeBytes;
    private long retainedBytes;

    public MemoryPressureService(
            @Value("${memory.pressure.target-bytes}") long targetBytes,
            @Value("${memory.pressure.chunk-size-bytes}") int chunkSizeBytes) {
        this.targetBytes = targetBytes;
        this.chunkSizeBytes = chunkSizeBytes;
    }

    @Scheduled(fixedDelayString = "${memory.pressure.interval-ms}")
    public synchronized void retainMemory() {
        if (retainedBytes >= targetBytes) {
            return;
        }

        int nextBlockSize = (int) Math.min(chunkSizeBytes, targetBytes - retainedBytes);
        byte[] block = new byte[nextBlockSize];
        block[0] = 1;
        retainedBlocks.add(block);
        retainedBytes += nextBlockSize;
    }
}
