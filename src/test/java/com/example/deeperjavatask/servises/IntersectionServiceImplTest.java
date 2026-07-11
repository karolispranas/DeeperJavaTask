package com.example.deeperjavatask.servises;

import com.example.deeperjavatask.dto.*;
import com.example.deeperjavatask.utils.GeometryUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
public class IntersectionServiceImplTest {

    @MockitoBean
    private GeometryUtils geometryUtils;

    @Autowired
    private IntersectionService intersectionService;

    private SquareDto validSquare;
    private LineDto crossingLine;

    @BeforeEach
    void setUp() {
        validSquare = new SquareDto();
        validSquare.setSideA(new LineDto(new PointDto(0, 0), new PointDto(10, 0)));
        validSquare.setSideB(new LineDto(new PointDto(10, 0), new PointDto(10, 10)));
        validSquare.setSideC(new LineDto(new PointDto(10, 10), new PointDto(0, 10)));
        validSquare.setSideD(new LineDto(new PointDto(0, 10), new PointDto(0, 0)));

        crossingLine = new LineDto(new PointDto(-5, 5), new PointDto(15, 5));
    }

    @Test
    void shouldReturnIntersectionPoints_whenLineCrossesSquare() {
        IntersectionPointDto point = new IntersectionPointDto(5, 5);

        when(geometryUtils.findIntersection(any(), any()))
                .thenReturn(point)
                .thenReturn(null)
                .thenReturn(point)
                .thenReturn(null);


        when(geometryUtils.samePoint(any(), any())).thenAnswer(invocation -> {
            IntersectionPointDto p1 = invocation.getArgument(0);
            IntersectionPointDto p2 = invocation.getArgument(1);
            return p1.x() == p2.x() && p1.y() == p2.y();
        });

        IntersectionResponse response = intersectionService.findIntersection(
                new IntersectionRequest(validSquare, crossingLine)
        );

        assertThat(response.points()).hasSize(1);
        assertThat(response.message()).contains("intersects the square in 1 point");
    }

    @Test
    void shouldThrowException_whenLineHasSameStartAndEndPoint() {
        LineDto zeroLengthLine = new LineDto(new PointDto(5, 5), new PointDto(5, 5));

        assertThatThrownBy(() ->
                intersectionService.findIntersection(new IntersectionRequest(validSquare, zeroLengthLine))
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("same startingPoint and endingPoint point");
    }

    @Test
    void shouldThrowException_whenSquareHasUnequalSides() {
        SquareDto badSquare = new SquareDto();
        badSquare.setSideA(new LineDto(new PointDto(0, 0), new PointDto(10, 0)));
        badSquare.setSideB(new LineDto(new PointDto(10, 0), new PointDto(10, 5))); // shorter side
        badSquare.setSideC(new LineDto(new PointDto(10, 5), new PointDto(0, 5)));
        badSquare.setSideD(new LineDto(new PointDto(0, 5), new PointDto(0, 0)));

        assertThatThrownBy(() ->
                intersectionService.findIntersection(new IntersectionRequest(badSquare, crossingLine))
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("equal length");
    }

    @Test
    void shouldThrowException_whenSquareSidesAreDisconnected() {
        SquareDto badSquare = new SquareDto();
        badSquare.setSideA(new LineDto(new PointDto(0, 0), new PointDto(10, 0)));
        badSquare.setSideB(new LineDto(new PointDto(10, 0), new PointDto(10, 10)));
        badSquare.setSideC(new LineDto(new PointDto(100, 10), new PointDto(90, 10)));
        badSquare.setSideD(new LineDto(new PointDto(0, 10), new PointDto(0, 0)));

        assertThatThrownBy(() ->
                intersectionService.findIntersection(new IntersectionRequest(badSquare, crossingLine))
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("connect");
    }

    @Test
    void shouldThrowException_whenRequestIsNull() {
        assertThatThrownBy(() -> intersectionService.findIntersection(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Request cannot be null");
    }

    @Test
    void shouldThrowException_whenLineIsNull() {
        assertThatThrownBy(() ->
                intersectionService.findIntersection(new IntersectionRequest(validSquare, null))
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Line cannot be null");
    }
}
