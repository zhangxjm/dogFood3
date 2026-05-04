package com.community.common;

import lombok.Data;
import java.io.Serializable;

@Data
public class PageQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long current = 1L;
    private Long size = 10L;
    private String keyword;
    private String status;
    private String sortField;
    private String sortOrder;
}
