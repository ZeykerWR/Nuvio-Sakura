//!DESC Nuvio-Downscale-Output
//!HOOK MAIN
//!BIND HOOKED
//!WHEN HOOKED.w OUTPUT.w 1.05 * >
//!WIDTH OUTPUT.w
//!HEIGHT OUTPUT.h
vec4 hook() {
    return 0.25 * (
        HOOKED_texOff(vec2(-0.42, -0.42)) +
        HOOKED_texOff(vec2(0.42, -0.42)) +
        HOOKED_texOff(vec2(-0.42, 0.42)) +
        HOOKED_texOff(vec2(0.42, 0.42)));
}
