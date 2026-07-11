package com.example.deeperjavatask.utils;

import com.example.deeperjavatask.dto.IntersectionPointDto;
import com.example.deeperjavatask.dto.LineDto;
import com.example.deeperjavatask.dto.PointDto;
import org.springframework.stereotype.Component;

@Component
public class GeometryUtils {

    public IntersectionPointDto findIntersection(LineDto l1, LineDto l2) {
        PointDto a = l1.startingPoint();
        PointDto b = l1.endingPoint();
        PointDto c = l2.startingPoint();
        PointDto d = l2.endingPoint();

        double x1 = a.x(), y1 = a.y();
        double x2 = b.x(), y2 = b.y();
        double x3 = c.x(), y3 = c.y();
        double x4 = d.x(), y4 = d.y();

        double denominator = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

        if (denominator == 0) {
            return null;
        }

        double px = ((x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4)) / denominator;
        double py = ((x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4)) / denominator;

        if (isOnSegment(px, py, l1) && isOnSegment(px, py, l2)) {
            return new IntersectionPointDto(px, py);
        }

        return null;
    }

    private boolean isOnSegment(double px, double py, LineDto line) {
        PointDto start = line.startingPoint();
        PointDto end = line.endingPoint();

        boolean onX = px >= Math.min(start.x(), end.x()) && px <= Math.max(start.x(), end.x());
        boolean onY = py >= Math.min(start.y(), end.y()) && py <= Math.max(start.y(), end.y());

        return onX && onY;
    }

    public boolean samePoint(IntersectionPointDto p1, IntersectionPointDto p2) {
        return p1.x() == p2.x() && p1.y() == p2.y();
    }
}
