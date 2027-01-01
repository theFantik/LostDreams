#version 150

in vec2 texCoord0;
uniform vec2 ScreenSize;
uniform vec4 Transition; // portal style, vanilla intensity, motion-scaled seconds, screen effects setting
out vec4 fragColor;

float hash(vec2 p) {
    vec3 s = fract(p.xyx * vec3(0.1031, 0.1030, 0.0973));
    s += dot(s, s.yzx + 33.33);
    return fract((s.x + s.y) * s.z);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = smoothstep(0.0, 1.0, fract(p));
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + 1.0), f.x), f.y);
}

// One drifting sprite per cell. Larger flecks have a four-pointed glint.
float sparks(vec2 p, float time, float size) {
    vec2 cell = floor(p);
    float seed = hash(cell);
    vec2 d = abs(fract(p) - 0.25 - 0.5 * vec2(seed, hash(cell + 7.0)));
    float brightness = 0.7 + 0.3 * sin(time * 2.8 + 60.0 * seed);
    float extent = (0.025 + 0.06 * seed) * brightness * size;
    float core = step(max(d.x, d.y), extent * 0.5);
    float rays = step(0.74, seed) * step(max(d.x, d.y) + 3.0 * min(d.x, d.y), extent * 1.9);
    return brightness * (max(core, rays) + 0.35 * max(0.0, 1.0 - length(d) * 5.0));
}

// Square spiral from the Lucid Sanctum, carved into a revolving band.
float rune(vec2 uv) {
    vec2 p = floor(uv * 11.0) - 5.0;
    float rim = max(abs(p.x), abs(p.y));
    bool outer = rim == 4.0 && !(p.x == -4.0 && p.y == 3.0);
    bool inner = rim == 2.0 && !(p.x == -2.0 && p.y == 1.0);
    bool link = (p.x == -3.0 && p.y == 2.0) || (p.y == 0.0 && p.x >= -1.0 && p.x <= 0.0);
    return (outer || inner || link) ? 1.0 : 0.0;
}

vec4 nullZone(vec2 p, vec2 view, float t) {
    float r = max(length(view), 0.005);
    float angle = atan(view.y, view.x) / 6.2831853;
    vec2 band = vec2(angle * 18.0 - t * 0.85, (r - 0.73) * 3.6);
    float halo = 1.0 - smoothstep(0.35, 0.99, abs(band.y - 0.5));
    float glyph = rune(fract(band)) * step(0.0, band.y) * step(band.y, 1.0);
    float trim = 1.0 - smoothstep(0.012, 0.034, abs(abs(band.y - 0.5) - 0.55));
    vec2 smoke = p * 3.2 + vec2(0, t * 0.56);
    float heat = noise(smoke) * 0.68 + noise(smoke * 2.9) * 0.32;
    float embers = sparks(p * 8.5 + vec2(t * 0.3, t * 2.2), t, 1.18);
    vec3 color = mix(vec3(0.075, 0.022, 0.046), vec3(0.83, 0.19, 0.036), heat * heat + 0.23 * halo);
    color += vec3(1.0, 0.48, 0.07) * (glyph + 0.64 * trim + heat * halo * 0.35);
    color += vec3(1.4, 0.83, 0.23) * embers;
    return vec4(color, glyph + embers + 0.4 * trim);
}

vec4 asteroids(vec2 p, float t) {
    float r = max(length(p), 0.01);
    float turn = atan(p.y, p.x) / 6.2831853;
    float dust = noise(p * 2.1 + vec2(0.18 * t, 0)) + 0.36 * noise(p * 6.5);
    vec3 color = mix(vec3(0.016, 0.012, 0.126), vec3(0.34, 0.12, 0.62), dust * dust);
    color += vec3(0.05, 0.34, 0.49) * smoothstep(0.42, 0.96, noise(p * 3.0 - 0.12 * t));
    // Logarithmic radial coordinates make the streaks accelerate away from the centre.
    float lane = turn * 156.0;
    float seed = hash(vec2(floor(lane), 53));
    float phase = fract(log(r) * 0.69 - (0.46 + seed * 0.57) * t + seed * 45.0);
    float line = max(0.0, 1.0 - abs(fract(lane) - 0.5) * 9.0);
    float streak = line * smoothstep(0.78, 1.0, phase) * smoothstep(0.25, 0.85, r);
    float stars = sparks(p * 12.0 / (1.0 + 0.095 * t), t, 1.12);
    color += mix(vec3(0.28, 0.97, 1.0), vec3(1.0, 0.58, 1.0), seed) * streak;
    color += vec3(0.85, 1.12, 1.38) * stars;
    return vec4(color, stars + streak);
}

vec4 skyblock(vec2 p, vec2 view, float t) {
    vec3 color = mix(vec3(0.09, 0.43, 0.94), vec3(0.42, 0.92, 1.0), 0.5 + view.y * 0.5);
    float distanceToEdge = max(abs(view.y), abs(view.x));
    // Two stepped banks of clouds drift across each other at different depths.
    vec2 cloud = floor(p * vec2(36.0, 54.0)) / vec2(36.0, 54.0);
    float edge = distanceToEdge * 0.74;
    float back = noise(cloud * vec2(1.85, 4.4) + vec2(t * 0.30, 0.0)) + edge;
    float front = noise(cloud * vec2(2.65, 6.7) + vec2(7.0 - t * 0.48, 4.0)) + edge;
    color = mix(color, vec3(0.69, 0.91, 1.0), 0.79 * step(0.91, back));
    color = mix(color, vec3(0.86, 0.96, 1.0), step(1.07, front));
    color = mix(color, vec3(1.0, 1.0, 0.98), step(1.20, front));
    float glint = sparks(p * 4.6 + vec2(-0.56 * t, 0.85 * t), t, 1.55);
    return vec4(color + vec3(glint), glint + step(1.07, front) * 0.23);
}

vec4 apartments(vec2 p, vec2 view, float t) {
    vec2 a = abs(view);
    float side = max(a.x, 0.06);
    // Parallel facades, with a different light pattern on each side of the courtyard.
    vec2 wall = vec2(3.1 / side + t * 1.1, p.y * 4.4 / side);
    vec2 cell = floor(wall) + vec2(0, 51.0 * sign(p.x));
    vec2 d = abs(fract(wall) - 0.5);
    float lit = step(0.57, hash(cell));
    float glass = step(d.x, 0.33) * step(d.y, 0.34);
    float panes = glass * step(0.026, d.x) * step(0.023, abs(fract(wall.y) - 0.38));
    float glow = max(0.0, 1.0 - length(d) * 1.5) * lit;
    vec3 concrete = vec3(0.31, 0.23, 0.21) + hash(cell + 6.0) * 0.13;
    concrete *= 1.0 - 0.32 * step(0.47, d.y);
    vec3 windows = mix(vec3(0.085, 0.061, 0.090), vec3(1.0, 0.76, 0.32), lit);
    vec3 facade = mix(concrete, windows, panes) + vec3(0.37, 0.22, 0.10) * glow;
    float skyline = step(a.y, side * (0.84 + 0.14 * hash(vec2(floor(wall.x), 5.0))));
    float focus = skyline * smoothstep(0.22, 0.93, side);
    vec3 haze = mix(vec3(0.97, 0.74, 0.43), vec3(0.39, 0.25, 0.22), a.y * a.y);
    float dust = sparks(p * 8.0 + vec2(0.35, 0.75) * t, t, 1.14);
    vec3 color = mix(haze, facade, focus) + vec3(1.0, 0.84, 0.48) * dust;
    return vec4(color, dust + focus * 0.35);
}

vec4 chess(vec2 p, float t) {
    float y = abs(p.y);
    float z = 1.0 / max(0.08, y);
    vec2 board = vec2(p.x * z * 2.3, z * 2.3 + t * 1.26);
    vec2 d = abs(fract(board) - 0.5);
    float light = mod(floor(board.x) + floor(board.y), 2.0);
    vec3 tile = mix(vec3(0.061, 0.048, 0.113), vec3(0.97, 0.91, 0.82), light);
    tile *= 1.0 - step(0.465, max(d.x, d.y)) * 0.32;
    tile += step(0.478, d.y) * vec3(0.25, 0.17, 0.10);
    float fog = smoothstep(0.13, 0.69, y);
    vec3 mist = mix(vec3(0.64, 0.39, 0.86), vec3(0.14, 0.09, 0.24), smoothstep(0.0, 0.75, y));
    float stars = sparks(p * 6.0 + vec2(0.0, t * 0.64), t, 1.18) * (1.0 - fog);
    return vec4(mix(mist, tile, fog) + vec3(1.0, 0.76, 0.45) * stars, stars + 0.28 * fog);
}

vec4 retrowave(vec2 p, float t) {
    float depth = max(0.04, p.y - 0.06);
    vec2 grid = vec2(p.x * 1.7, 1.0) / depth + vec2(0.0, 1.55*t);
    vec2 cell = abs(fract(grid + 0.5) - 0.5);
    float lines = 1.0 - smoothstep(0.015, 0.045, min(cell.x, cell.y));
    float glow = exp(-12.0 * abs(p.y - 0.06));
    vec2 disc = p + vec2(0.0, 0.23);
    float sun = step(length(disc), 0.36) * max(step(disc.y, -0.07), step(0.26, fract(disc.y * 10.0)));
    float stars = sparks(p*5.0, t, 1.12) * step(p.y, 0.0);
    vec3 violet = vec3(0.07,0.012,0.18) + glow*vec3(0.58,0.035,0.8);
    float neon = mix(sun, lines, smoothstep(0.05,0.15,p.y));
    return vec4(violet + neon*vec3(0.91,0.06,0.96) + stars*vec3(1.0,0.61,1.0), 0.39*neon+stars);
}

void main() {
    float intensity = Transition.y;
    float t = Transition.z;
    vec2 view = texCoord0 * 2.0 - 1.0;
    vec2 aspect = vec2(ScreenSize.x / ScreenSize.y, 1.0);
    vec2 p = (floor(view * aspect * 128.0) + 0.5) / 128.0;
    vec4 layer;
    if (Transition.x < 0.5) layer = nullZone(p, p / aspect, t);
    else if (Transition.x < 1.5) layer = asteroids(p, t);
    else if (Transition.x < 2.5) layer = skyblock(p, p / aspect, t);
    else if (Transition.x < 3.5) layer = apartments(p, p / aspect, t);
    else if (Transition.x < 4.5) layer = chess(p, t);
    else layer = retrowave(p, t);

    // Keep the crosshair clear until the final part of the transition.
    float edge = smoothstep(0.24, 1.13, length(view));
    float closeIn = smoothstep(0.68, 1.0, intensity);
    float opacity = mix(0.11 + 0.70 * edge, 0.96, closeIn) + layer.a * (0.16 + 0.42 * edge);
    float fade = smoothstep(0.0, 0.32, intensity) * (0.55 + intensity * 0.45);
    fragColor = vec4(layer.rgb, min(1.0, opacity) * fade * mix(0.58, 1.0, Transition.w));
}
