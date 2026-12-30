#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float Time;
uniform float TextWidth;
uniform float TextHeight;
uniform float Split;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 textPos;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(127.31, 311.17));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}

void main() {
    vec2 uv = textPos / vec2(TextWidth, TextHeight) + 0.5;
    float diagonal = uv.x + uv.y - 1.0;
    if ((Split < 0.0 && diagonal > 0.0) || (Split > 0.0 && diagonal <= 0.0)) {
        discard;
    }
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a < 0.1) {
        discard;
    }

    // 圣金流光
    float wave = 0.5 + 0.5 * sin((uv.x + uv.y) * 9.0 - Time * 2.6);
    vec3 color = mix(vec3(1.0, 0.78, 0.26), vec3(1.0, 0.97, 0.86), smoothstep(0.15, 0.85, wave));

    // 星辉闪烁
    vec2 sparklePos = textPos / 3.0;
    vec2 cell = floor(sparklePos);
    vec2 local = fract(sparklePos) - 0.5;
    float seed = hash21(cell);
    float twinkle = pow(max(sin(Time * (2.0 + seed * 3.0) + seed * 6.2831), 0.0), 8.0);
    vec2 offset = vec2(hash21(cell + 3.7), hash21(cell + 9.3)) - 0.5;
    float glint = twinkle * (1.0 - smoothstep(0.0, 0.28, length(local - offset * 0.5)));
    color += vec3(1.0, 0.98, 0.9) * glint * (0.7 + abs(Split) * 0.8);

    float pulse = 0.88 + 0.12 * sin(Time * 1.8);
    fragColor = vec4(color * ColorModulator.rgb * pulse, vertexColor.a);
}
