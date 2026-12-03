#ifndef ANLAND_WHEEL_STEPS_H
#define ANLAND_WHEEL_STEPS_H
#include <math.h>
/* Ten protocol distance units are one Android wheel detent. */
static inline int anland_wheel_steps(double *remainder, double distance)
{
    if (!isfinite(distance))
        return 0;
    double total = *remainder + distance;
    /* Bound conversion for malformed input without affecting real scrolling. */
    if (total > 1000000.) total = 1000000.;
    if (total < -1000000.) total = -1000000.;
    int steps = (int)(total / 10.);
    *remainder = total - steps * 10.;
    return steps;
}
#endif
