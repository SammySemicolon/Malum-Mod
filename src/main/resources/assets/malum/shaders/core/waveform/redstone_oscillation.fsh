#version 150

#moj_import <lodestone:common_math.glsl>

uniform sampler2D Sampler0;
uniform float GameTime;
uniform vec4 ColorModulator;

uniform float LumiTransparency;
uniform float Width;
uniform float Height;

uniform float TimeOffset;
uniform float Speed;

uniform float XFrequency;
uniform float YFrequency;
uniform float XIntensity;
uniform float YIntensity;
uniform vec4 UVCoordinates;

uniform float OscillationFrequency;
uniform float OscillationPullRadius;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    float time = GameTime * Speed + TimeOffset;
    vec2 uv = texCoord0;
    vec2 uCap = vec2(UVCoordinates.x, UVCoordinates.y);
    vec2 vCap = vec2(UVCoordinates.z, UVCoordinates.w);

    if (Width > 0.0){
        uv.x = floor(uv.x* Width)/ Width;
    }
    if (Height > 0.0){
        uv.y = floor(uv.y* Height)/ Height;
    }
    float difference = uv.x - OscillationFrequency;
    float offset = abs(difference);
    if (offset > OscillationPullRadius) {
        offset = OscillationPullRadius;
    }
    float delta = offset / OscillationPullRadius;
    delta = 1. - delta;

    float xOffset = cos(uv.y*XFrequency+time);
    float yOffset = sin(uv.x*YFrequency+time);
    xOffset *= XIntensity*delta;
    yOffset *= YIntensity*delta;
    uv.x += xOffset;
    uv.y += yOffset;

    uv.x = clamp(uv.x, uCap.x, uCap.y);
    uv.y = clamp(uv.y, vCap.x, vCap.y);
    vec4 textureColor = texture(Sampler0, uv);
    if (textureColor.a == 0) {
        discard;
    }
    vec4 color = transformColor(textureColor, LumiTransparency, vertexColor, ColorModulator);
    fragColor = color;
}
