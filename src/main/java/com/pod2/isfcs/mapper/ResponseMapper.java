package com.pod2.isfcs.mapper;

import com.pod2.isfcs.dto.response.ResponseDTO;
import com.pod2.isfcs.entity.Response;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ResponseMapper {
    ResponseMapper mapper = Mappers.getMapper(ResponseMapper.class);

    ResponseDTO toResponseDto(Response response);
    List<ResponseDTO> toResponseDtoList(List<Response> responses);
}
