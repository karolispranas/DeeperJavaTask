package com.example.deeperjavatask.servises;

import com.example.deeperjavatask.dto.*;
import com.example.deeperjavatask.utils.GeometryUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IntersectionServiceImpl implements IntersectionService {

    private final GeometryUtils geometryUtils;

    @Override
    public IntersectionResponse findIntersection(IntersectionRequest request) {
        validateRequest(request);

        List<IntersectionPointDto> intersections = new ArrayList<>();

        for (LineDto edge : request.getSquare().getLines()) {
            IntersectionPointDto point = geometryUtils.findIntersection(request.getLine(), edge);

            if (point != null && intersections.stream().noneMatch(p -> geometryUtils.samePoint(p, point))) {
                intersections.add(point);
            }
        }

        String message = buildMessage(intersections);
        return new IntersectionResponse(intersections, message);
    }

    private String buildMessage(List<IntersectionPointDto> points) {
        if (points.isEmpty()) {
            return "The line does not intersect the square.";
        }

        String pointsStr = points.stream()
                .map(IntersectionPointDto::toString)
                .collect(Collectors.joining(", "));

        return String.format("The line intersects the square in %d point(s): %s",
                points.size(), pointsStr);
    }

    private void validateRequest(IntersectionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.getSquare() == null) {
            throw new IllegalArgumentException("Square cannot be null");
        }
        if (request.getLine() == null) {
            throw new IllegalArgumentException("Line cannot be null");
        }

        validateSquare(request.getSquare());
        validateLine(request.getLine());
    }

    private void validateSquare(SquareDto square) {
        List<LineDto> lines = square.getLines();

        if (lines.size() != 4) {
            throw new IllegalArgumentException("Square must have exactly 4 sides");
        }

        double sideLength = -1.0;

        for (LineDto line : lines) {
            double length = calculateLength(line);

            if (length <= 0) {
                throw new IllegalArgumentException("Square sides cannot have zero length");
            }

            if (sideLength == -1.0) sideLength = length;
            else if (Math.abs(length - sideLength) > 0.001) {
                throw new IllegalArgumentException("All sides of the square must be equal length");
            }
        }

        for (int i = 0; i < 4; i++) {
            LineDto current = lines.get(i);
            LineDto next = lines.get((i + 1) % 4);

            if (!isPerpendicular(current, next)) {
                throw new IllegalArgumentException("Square must have 90-degree angles");
            }

            if (!isConnected(current, next)) {
                throw new IllegalArgumentException("Square sides must connect end-to-start in order");
            }
        }
    }

    private void validateLine(LineDto line) {
        if (line.startingPoint() == null || line.endingPoint() == null) {
            throw new IllegalArgumentException("Line must have both startingPoint and endingPoint points");
        }
        if (line.startingPoint().x() == line.endingPoint().x() && line.startingPoint().y() == line.endingPoint().y()) {
            throw new IllegalArgumentException("Line cannot have the same startingPoint and endingPoint point");
        }
    }

    private double calculateLength(LineDto line) {
        double dx = line.endingPoint().x() - line.startingPoint().x();
        double dy = line.endingPoint().y() - line.startingPoint().y();
        return Math.sqrt(dx * dx + dy * dy);
    }

    private boolean isPerpendicular(LineDto l1, LineDto l2) {
        double dx1 = l1.endingPoint().x() - l1.startingPoint().x();
        double dy1 = l1.endingPoint().y() - l1.startingPoint().y();
        double dx2 = l2.endingPoint().x() - l2.startingPoint().x();
        double dy2 = l2.endingPoint().y() - l2.startingPoint().y();

        return Math.abs(dx1 * dx2 + dy1 * dy2) < 0.001;
    }

    private boolean isConnected(LineDto current, LineDto next) {
        return current.endingPoint().x() == next.startingPoint().x()
                && current.endingPoint().y() == next.startingPoint().y();
    }
}