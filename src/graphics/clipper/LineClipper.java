package graphics.clipper;

import java.util.Optional;

import transforms.Point3D;

public final class LineClipper {
    
    public record ClippedSegment(Point3D start, Point3D end) {}

    public static Optional<ClippedSegment> clip(Point3D start, Point3D end){
        //Start with full segment
        //t measure position
        //t(0) == start, t(1) == end
        double tStart = 0.0;
        double tEnd = 1.0;

        //Points inside a clip plane have non-negative distances
        double[] startDistances = planeDistances(start);
        double[] endDistances = planeDistances(end);

        for(int i = 0; i < startDistances.length; i++){
            double startDistance = startDistances[i];
            double endDistance = endDistances[i];

            if(startDistance < 0 && endDistance < 0){
                //Both points are outside the clip plane, reject segment
                return Optional.empty();
            } else if(startDistance < 0){
                //Start point is outside, move it to the intersection with the clip plane
                double t = startDistance / (startDistance - endDistance);
                tStart = Math.max(tStart, t);
            } else if(endDistance < 0){
                //End point is outside, move it to the intersection with the clip plane
                double t = startDistance / (startDistance - endDistance);
                tEnd = Math.min(tEnd, t);
            }
        }

        Point3D clippedStart = interpolate(start, end, tStart);
        Point3D clippedEnd = interpolate(start, end, tEnd);

        if(clippedStart.getW() <= 0 || clippedEnd.getW() <= 0){
            //Both points are behind the camera, reject segment
            return Optional.empty();
        }

        return Optional.of(new ClippedSegment(clippedStart, clippedEnd));
    }

    private static double[] planeDistances(Point3D point){
        //Clipping in homogeneous (clip) space: a point is inside when
        //-w <= x <= w, -w <= y <= w, -w <= z <= w and w > 0.
        double[] distances = new double[6];
        double w = point.getW();
        distances[0] = w + point.getX(); // Left
        distances[1] = w - point.getX(); // Right
        distances[2] = w + point.getY(); // Bottom
        distances[3] = w - point.getY(); // Top
        distances[4] = w + point.getZ(); // Near
        distances[5] = w - point.getZ(); // Far
        return distances;
    }

    private static Point3D interpolate(Point3D start, Point3D end, double t){
        //Interpolate all four components so w survives until the
        //perspective divide in Viewport.toWindow.
        double x = start.getX() + (end.getX() - start.getX()) * t;
        double y = start.getY() + (end.getY() - start.getY()) * t;
        double z = start.getZ() + (end.getZ() - start.getZ()) * t;
        double w = start.getW() + (end.getW() - start.getW()) * t;

        return new Point3D(x, y, z, w);
    }
}
