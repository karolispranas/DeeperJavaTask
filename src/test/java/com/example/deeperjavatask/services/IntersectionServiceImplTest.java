package com.example.deeperjavatask.services;

import com.example.deeperjavatask.dto.*;
import com.example.deeperjavatask.exceptions.InvalidGeometryException;
import com.example.deeperjavatask.utils.GeometryUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class IntersectionServiceImplTest {

    private SquareDto validSquare;
    private LineDto crossingLine;

    @BeforeEach
    void setUp() {
        validSquare = new SquareDto(
                new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0)),
                new LineDto(new PointDto(10.0, 0.0), new PointDto(10.0, 10.0)),
                new LineDto(new PointDto(10.0, 10.0), new PointDto(0.0, 10.0)),
                new LineDto(new PointDto(0.0, 10.0), new PointDto(0.0, 0.0))
        );

        crossingLine = new LineDto(new PointDto(-5.0, 5.0), new PointDto(15.0, 5.0));
    }

    @Test
    void shouldReturnTwoRealIntersectionPoints_whenLineCrossesSquare() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());

        IntersectionResponse response = service.findIntersection(new IntersectionRequest(validSquare, crossingLine));

        assertThat(response.points()).hasSize(2);
        assertThat(response.points()).extracting(IntersectionPointDto::x).containsExactlyInAnyOrder(0.0, 10.0);
        assertThat(response.points()).extracting(IntersectionPointDto::y).containsOnly(5.0);
        assertThat(response.message()).contains("intersects the square in 2 point(s)");
    }

    @Test
    void shouldReturnNoPoints_whenLineDoesNotTouchSquare() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        LineDto missingLine = new LineDto(new PointDto(20.0, 20.0), new PointDto(30.0, 30.0));

        IntersectionResponse response = service.findIntersection(new IntersectionRequest(validSquare, missingLine));

        assertThat(response.points()).isEmpty();
        assertThat(response.message()).isEqualTo("The line does not intersect the square.");
    }

    @Test
    void shouldReturnNoPoints_whenLineIsFullyInsideSquare() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        LineDto insideLine = new LineDto(new PointDto(3.0, 3.0), new PointDto(7.0, 7.0));

        IntersectionResponse response = service.findIntersection(new IntersectionRequest(validSquare, insideLine));

        assertThat(response.points()).isEmpty();
    }

    @Test
    void shouldReturnExactlyOnePoint_whenLinePassesThroughACorner() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        LineDto cornerLine = new LineDto(new PointDto(-5.0, -5.0), new PointDto(5.0, 5.0));

        IntersectionResponse response = service.findIntersection(new IntersectionRequest(validSquare, cornerLine));

        assertThat(response.points()).hasSize(1);
        assertThat(response.points().get(0).x()).isEqualTo(0.0);
        assertThat(response.points().get(0).y()).isEqualTo(0.0);
    }

    @Test
    void shouldDedupePoints_usingGeometryUtilsSamePoint() {
        GeometryUtils mockGeometryUtils = Mockito.mock(GeometryUtils.class);
        IntersectionServiceImpl service = new IntersectionServiceImpl(mockGeometryUtils);

        IntersectionPointDto point = new IntersectionPointDto(5, 5);

        when(mockGeometryUtils.findIntersection(any(), any()))
                .thenReturn(point)
                .thenReturn(null)
                .thenReturn(point)
                .thenReturn(null);

        when(mockGeometryUtils.samePoint(any(), any())).thenAnswer(invocation -> {
            IntersectionPointDto p1 = invocation.getArgument(0);
            IntersectionPointDto p2 = invocation.getArgument(1);
            return p1.x() == p2.x() && p1.y() == p2.y();
        });

        IntersectionResponse response = service.findIntersection(new IntersectionRequest(validSquare, crossingLine));

        assertThat(response.points()).hasSize(1);
        assertThat(response.message()).contains("intersects the square in 1 point");
    }

    @Test
    void shouldThrowInvalidGeometryException_whenLineHasSameStartAndEndPoint() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        LineDto zeroLengthLine = new LineDto(new PointDto(5.0, 5.0), new PointDto(5.0, 5.0));

        assertThatThrownBy(() ->
                service.findIntersection(new IntersectionRequest(validSquare, zeroLengthLine))
        )
                .isInstanceOf(InvalidGeometryException.class)
                .hasMessageContaining("same startingPoint and endingPoint point");
    }

    @Test
    void shouldThrowInvalidGeometryException_whenSquareHasUnequalSides() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        SquareDto badSquare = new SquareDto(
                new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0)),
                new LineDto(new PointDto(10.0, 0.0), new PointDto(10.0, 5.0)), // shorter side
                new LineDto(new PointDto(10.0, 5.0), new PointDto(0.0, 5.0)),
                new LineDto(new PointDto(0.0, 5.0), new PointDto(0.0, 0.0))
        );

        assertThatThrownBy(() ->
                service.findIntersection(new IntersectionRequest(badSquare, crossingLine))
        )
                .isInstanceOf(InvalidGeometryException.class)
                .hasMessageContaining("equal length");
    }

    @Test
    void shouldAcceptSquare_withTinyRelativeRoundingError() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        SquareDto nearSquare = new SquareDto(
                new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0000001, 0.0)),
                new LineDto(new PointDto(10.0000001, 0.0), new PointDto(10.0000001, 10.0)),
                new LineDto(new PointDto(10.0000001, 10.0), new PointDto(0.0, 10.0)),
                new LineDto(new PointDto(0.0, 10.0), new PointDto(0.0, 0.0))
        );

        org.assertj.core.api.Assertions.assertThatCode(() ->
                service.findIntersection(new IntersectionRequest(nearSquare, crossingLine))
        ).doesNotThrowAnyException();
    }

    @Test
    void shouldThrowInvalidGeometryException_whenSquareSidesAreDisconnected() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());
        SquareDto badSquare = new SquareDto(
                new LineDto(new PointDto(0.0, 0.0), new PointDto(10.0, 0.0)),
                new LineDto(new PointDto(10.0, 0.0), new PointDto(10.0, 10.0)),
                new LineDto(new PointDto(100.0, 10.0), new PointDto(90.0, 10.0)),
                new LineDto(new PointDto(0.0, 10.0), new PointDto(0.0, 0.0))
        );

        assertThatThrownBy(() ->
                service.findIntersection(new IntersectionRequest(badSquare, crossingLine))
        )
                .isInstanceOf(InvalidGeometryException.class)
                .hasMessageContaining("connect");
    }

    @Test
    void shouldThrowInvalidGeometryException_whenRequestIsNull() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());

        assertThatThrownBy(() -> service.findIntersection(null))
                .isInstanceOf(InvalidGeometryException.class)
                .hasMessageContaining("Request cannot be null");
    }

    @Test
    void shouldThrowInvalidGeometryException_whenLineIsNull() {
        IntersectionServiceImpl service = new IntersectionServiceImpl(new GeometryUtils());

        assertThatThrownBy(() ->
                service.findIntersection(new IntersectionRequest(validSquare, null))
        )
                .isInstanceOf(InvalidGeometryException.class)
                .hasMessageContaining("Line cannot be null");
    }
}
