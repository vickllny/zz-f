package com.vickllny.zz.dto;

import lombok.Data;

@Data
public class KV<K, V> {

    private K key;

    private V value;

    public KV(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public KV(){}
}
