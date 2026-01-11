package com.seerworks.ai.rag.dto;

import java.util.List;

public record Recipe(String name, String instructions, List<Ingredient> ingredients) {}