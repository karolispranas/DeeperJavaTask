package com.example.deeperjavatask.utils;

import com.example.deeperjavatask.dto.IntersectionPointDto;
import com.example.deeperjavatask.dto.LineDto;
import com.example.deeperjavatask.dto.PointDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class GeometryUtilsTest {

    private final GeometryUtils geometryUtils = new GeometryUtils();

    @Test
    void shouldFindIntersection_whenLinesCross() {
        LineDto line1 = new LineDto(new PointDto(0.0, 5.0), new PointDto(10.0, 5.0));
        LineDto line2 = new LineDto(new PointDto(5.0, 0.0), new PointDto(5.0, 10.0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNotNull();
        assertThat(result.x()).isEqualTo(5.0);
        assertThat(result.y()).isEqualTo(5.0);
    }

    @Test
    void shouldReturnNull_whenLinesAreParallel() {
        LineDto line1 = new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0));
        LineDto line2 = new LineDto(new PointDto(0.0, 5.0), new PointDto(10.0, 5.0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNull_whenLinesDoNotIntersect() {
        LineDto line1 = new LineDto(new PointDto(0.0, 0.0), new PointDto(5.0, 5.0));
        LineDto line2 = new LineDto(new PointDto(10.0, 10.0), new PointDto(15.0, 15.0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNull_whenSegmentsAreCollinearAndOverlapping() {
        LineDto line1 = new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0));
        LineDto line2 = new LineDto(new PointDto(5.0, 0.0), new PointDto(15.0, 0.0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNull();
    }

    @Test
    void shouldFindIntersection_atSegmentEndpoint() {
        LineDto line1 = new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0));
        LineDto line2 = new LineDto(new PointDto(10.0, -5.0), new PointDto(10.0, 5.0));

        var result = geometryUtils.findIntersection(line1, line2);

        assertThat(result).isNotNull();
        assertThat(result.x()).isEqualTo(10.0);
        assertThat(result.y()).isEqualTo(0.0);
    }

    @Test
    void shouldFindIntersection_whenLineIsTangentToACorner() {
        LineDto edgeA = new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0));
        LineDto tangentLine = new LineDto(new PointDto(-5.0, -5.0), new PointDto(0.0, 0.0));

        var result = geometryUtils.findIntersection(tangentLine, edgeA);

        assertThat(result).isNotNull();
        assertThat(result.x()).isEqualTo(0.0);
        assertThat(result.y()).isEqualTo(0.0);
    }

    @Test
    void shouldNotReturnNegativeZero_whenIntersectionCoordinateIsExactlyZero() {
        LineDto horizontalLine = new LineDto(new PointDto(-5.0, 5.0), new PointDto(15.0, 5.0));
        LineDto edgeOnYAxis = new LineDto(new PointDto(0.0, 10.0), new PointDto(0.0, 0.0));

        var result = geometryUtils.findIntersection(horizontalLine, edgeOnYAxis);

        assertThat(result).isNotNull();
        assertThat(Double.doubleToRawLongBits(result.x())).isEqualTo(Double.doubleToRawLongBits(0.0));
    }

    @Test
    void samePoint_shouldTreatNearlyEqualCoordinatesAsSame() {
        IntersectionPointDto p1 = new IntersectionPointDto(5.0, 5.0);
        IntersectionPointDto p2 = new IntersectionPointDto(5.0 + 1e-12, 5.0 - 1e-12);

        assertThat(geometryUtils.samePoint(p1, p2)).isTrue();
    }

    @Test
    void samePoint_shouldTreatClearlyDifferentCoordinatesAsDifferent() {
        IntersectionPointDto p1 = new IntersectionPointDto(5.0, 5.0);
        IntersectionPointDto p2 = new IntersectionPointDto(5.1, 5.0);

        assertThat(geometryUtils.samePoint(p1, p2)).isFalse();
    }
}
