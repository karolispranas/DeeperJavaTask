package com.example.deeperjavatask.services;

import com.example.deeperjavatask.dto.*;
import com.example.deeperjavatask.exceptions.InvalidGeometryException;
import com.example.deeperjavatask.utils.GeometryUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IntersectionServiceImpl implements IntersectionService {

    private static final double RELATIVE_TOLERANCE = 1e-6;

    private final GeometryUtils geometryUtils;

    @Override
    public IntersectionResponse findIntersection(IntersectionRequest request) {
        validateRequest(request);

        List<IntersectionPointDto> intersections = new ArrayList<>();

        for (LineDto edge : request.square().getLines()) {
            IntersectionPointDto point = geometryUtils.findIntersection(request.line(), edge);

            if (point != null && intersections.stream().noneMatch(p -> geometryUtils.samePoint(p, point))) {
                intersections.add(point);
            }
        }

        log.debug("Computed {} intersection point(s)", intersections.size());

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
            throw new InvalidGeometryException("Request cannot be null");
        }
        if (request.square() == null) {
            throw new InvalidGeometryException("Square cannot be null");
        }
        if (request.line() == null) {
            throw new InvalidGeometryException("Line cannot be null");
        }

        validateSquare(request.square());
        validateLine(request.line());
    }

    private void validateSquare(SquareDto square) {
        List<LineDto> lines = square.getLines();

        if (lines.size() != 4) {
            throw new InvalidGeometryException("Square must have exactly 4 sides");
        }

        double sideLength = -1.0;

        for (LineDto line : lines) {
            double length = calculateLength(line);

            if (length <= 0) {
                throw new InvalidGeometryException("Square sides cannot have zero length");
            }

            if (sideLength == -1.0) sideLength = length;
            else if (!approximatelyEqual(length, sideLength)) {
                throw new InvalidGeometryException("All sides of the square must be equal length");
            }
        }

        for (int i = 0; i < 4; i++) {
            LineDto current = lines.get(i);
            LineDto next = lines.get((i + 1) % 4);

            if (!isPerpendicular(current, next)) {
                throw new InvalidGeometryException("Square must have 90-degree angles");
            }

            if (!isConnected(current, next)) {
                throw new InvalidGeometryException("Square sides must connect end-to-start in order");
            }
        }
    }

    private void validateLine(LineDto line) {
        if (line.startingPoint() == null || line.endingPoint() == null) {
            throw new InvalidGeometryException("Line must have both startingPoint and endingPoint points");
        }
        if (line.startingPoint().x().equals(line.endingPoint().x()) && line.startingPoint().y().equals(line.endingPoint().y())) {
            throw new InvalidGeometryException("Line cannot have the same startingPoint and endingPoint point");
        }
    }

    private double calculateLength(LineDto line) {
        double dx = line.endingPoint().x() - line.startingPoint().x();
        double dy = line.endingPoint().y() - line.startingPoint().y();
        return Math.sqrt(dx * dx + dy * dy);
    }

    private boolean approximatelyEqual(double a, double b) {
        double scale = Math.max(Math.abs(a), Math.abs(b));
        return Math.abs(a - b) <= RELATIVE_TOLERANCE * Math.max(scale, 1.0);
    }

    private boolean isPerpendicular(LineDto l1, LineDto l2) {
        double dx1 = l1.endingPoint().x() - l1.startingPoint().x();
        double dy1 = l1.endingPoint().y() - l1.startingPoint().y();
        double dx2 = l2.endingPoint().x() - l2.startingPoint().x();
        double dy2 = l2.endingPoint().y() - l2.startingPoint().y();

        double len1 = Math.sqrt(dx1 * dx1 + dy1 * dy1);
        double len2 = Math.sqrt(dx2 * dx2 + dy2 * dy2);
        if (len1 == 0 || len2 == 0) {
            return false;
        }

        double cosAngle = (dx1 * dx2 + dy1 * dy2) / (len1 * len2);
        return Math.abs(cosAngle) <= RELATIVE_TOLERANCE;
    }

    private boolean isConnected(LineDto current, LineDto next) {
        return current.endingPoint().x().equals(next.startingPoint().x())
                && current.endingPoint().y().equals(next.startingPoint().y());
    }
}