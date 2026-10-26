package starter.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ExceptionResponseDTO<E>{
    private Integer status;

    private String hostName;

    private String path;

    private Date createTime;

    private E message;
}
