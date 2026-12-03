#include <assert.h>
#include "../../main/jni/wheel_steps.h"
int main(void) {
    double r = 0., horizontal = 0.;
    assert(anland_wheel_steps(&r, 10.) == 1);
    assert(anland_wheel_steps(&r, -10.) == -1);
    assert(anland_wheel_steps(&r, 30.) == 3);
    for (int i = 0; i < 3; i++) assert(anland_wheel_steps(&r, 2.5) == 0);
    assert(anland_wheel_steps(&r, 2.5) == 1);
    assert(anland_wheel_steps(&r, -6.) == 0);
    assert(anland_wheel_steps(&horizontal, 10.) == 1);
    assert(anland_wheel_steps(&r, -4.) == -1);
    assert(anland_wheel_steps(&r, NAN) == 0);
    assert(r == 0.);
    return 0;
}
