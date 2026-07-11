package com.example.deeperjavatask.servises;

import com.example.deeperjavatask.dto.IntersectionRequest;
import com.example.deeperjavatask.dto.IntersectionResponse;

public interface IntersectionService {

    IntersectionResponse findIntersection(IntersectionRequest intersectionRequest);
}
