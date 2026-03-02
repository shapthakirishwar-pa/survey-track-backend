package com.pod2.isfcs.mapper;


import com.pod2.isfcs.dto.response.SurveyDTO;
import com.pod2.isfcs.entity.Survey;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SurveyMapper {
    SurveyMapper mapper = Mappers.getMapper(SurveyMapper.class);

    SurveyDTO toSurveyDto(Survey survey);
    List<SurveyDTO> toSurveyDtoList(List<Survey> surveys);
}
