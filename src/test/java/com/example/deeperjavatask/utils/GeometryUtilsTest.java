package com.example.deeperjavatask.utils;

import com.example.deeperjavatask.dto.LineDto;
import com.example.deeperjavatask.dto.PointDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class GeometryUtilsTest {

    private final GeometryUtils geometryUtils = new GeometryUtils();

    @Test
    void shouldFindIntersection_whenLinesCross() {
        LineDto line1 = new LineDto(new PointDto(0, 5), new PointDto(10, 5));
        LineDto line2 = new LineDto(new PointDto(5, 0), new PointDto(5, 10));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNotNull();
        assertThat(result.x()).isEqualTo(5.0);
        assertThat(result.y()).isEqualTo(5.0);
    }

    @Test
    void shouldReturnNull_whenLinesAreParallel() {
        LineDto line1 = new LineDto(new PointDto(0, 0), new PointDto(10, 0));
        LineDto line2 = new LineDto(new PointDto(0, 5), new PointDto(10, 5));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNull_whenLinesDoNotIntersect() {
        LineDto line1 = new LineDto(new PointDto(0, 0), new PointDto(5, 5));
        LineDto line2 = new LineDto(new PointDto(10, 10), new PointDto(15, 15));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNull_whenSegmentsAreCollinearAndOverlapping() {
        LineDto line1 = new LineDto(new PointDto(0, 0), new PointDto(10, 0));
        LineDto line2 = new LineDto(new PointDto(5, 0), new PointDto(15, 0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldFindIntersection_atSegmentEndpoint() {
        LineDto line1 = new LineDto(new PointDto(0, 0), new PointDto(10, 0));
        LineDto line2 = new LineDto(new PointDto(10, -5), new PointDto(10, 5));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNotNull();
        assertThat(result.x()).isEqualTo(10.0);
        assertThat(result.y()).isEqualTo(0.0);
    }
}
