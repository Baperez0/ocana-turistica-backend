package com.ocana.turistica.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpeningHours {
    private String open;
    private String close;
    private boolean closed;
}
