#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float Time;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 modelPos;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(127.31, 311.17));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a < 0.1) {
        discard;
    }

    // 圣金流光：沿剑身斜向流动的金白渐变
    float flow = modelPos.x + modelPos.y;
    float wave = 0.5 + 0.5 * sin(flow * 7.0 - Time * 2.2);
    vec3 color = mix(vec3(1.0, 0.78, 0.26), vec3(1.0, 0.97, 0.86), smoothstep(0.15, 0.85, wave));

    // 星辉闪烁：随机星点明灭
    vec2 sparklePos = modelPos * 8.0;
    vec2 cell = floor(sparklePos);
    vec2 local = fract(sparklePos) - 0.5;
    float seed = hash21(cell);
    float twinkle = pow(max(sin(Time * (2.0 + seed * 3.0) + seed * 6.2831), 0.0), 8.0);
    vec2 offset = vec2(hash21(cell + 3.7), hash21(cell + 9.3)) - 0.5;
    float glint = twinkle * smoothstep(0.22, 0.0, length(local - offset * 0.5));
    color += vec3(1.0, 0.98, 0.9) * glint * 1.1;

    float pulse = 0.88 + 0.12 * sin(Time * 1.8);
    fragColor = vec4(color * ColorModulator.rgb * pulse, vertexColor.a);
}
