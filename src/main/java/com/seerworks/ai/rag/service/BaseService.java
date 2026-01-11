package com.seerworks.ai.rag.service;

import org.modelmapper.ModelMapper;

public abstract class BaseService {
    private ModelMapper modelMapper = new ModelMapper(); 

    public ModelMapper getModelMapper() {
        return modelMapper;
    }
}
