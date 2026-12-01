package algorithm;

import model.Path;
import model.PathRequest;

public interface PathFinder {

    Path findPath(PathRequest request);

}