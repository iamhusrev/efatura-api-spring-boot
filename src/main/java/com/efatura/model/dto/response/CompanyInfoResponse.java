package com.efatura.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyInfoResponse {

    private String taxNumber;
    private Map<String, Object> data;
}
