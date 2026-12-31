package io.joyoungc.batch.example.item;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

public class ExampleItemWriter implements ItemWriter<String> {

    @Override
    public void write(Chunk<? extends String> items) {
        items.forEach(System.out::println);
    }
}
