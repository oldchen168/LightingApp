package com.example.lightingapp

/**
 * 24 种人像打光效果，完全对应视频中的列表。
 * prompt 经过优化，适合用于图像重打光（relight）模型。
 */
data class LightingStyle(
    val id: Int,
    val nameCn: String,
    val nameEn: String,
    val prompt: String,
    val description: String
)

val lightingStyles = listOf(
    LightingStyle(
        1, "伦勃朗光", "Rembrandt",
        "Relight this portrait with authentic Rembrandt lighting. Place a soft key light approximately 45 degrees to one side and slightly above eye level. Create a distinct inverted triangle of light on the shadowed cheek under the eye, formed by the nose shadow connecting with the cheek shadow. Keep deep but readable shadows on the other side of the face. Preserve the subject's identity, pose, expression, clothing, hairstyle and background exactly. Only change the lighting.",
        "经典三角光，阴影侧脸颊有小三角亮区，戏剧感强"
    ),
    LightingStyle(
        2, "蚌壳光", "Clamshell",
        "Relight this portrait with professional clamshell lighting. Main soft light from above the face angled down, combined with a strong fill or reflector from below the chin angled up, creating even, flattering, almost shadowless illumination while still showing natural skin texture and catchlights in the eyes. Preserve identity, pose, clothing and composition. Only change lighting.",
        "美容级柔光，上下夹光，皮肤干净均匀"
    ),
    LightingStyle(
        3, "分割光", "Split Lighting",
        "Relight this portrait with classic split lighting. Place a hard or moderately soft light at 90 degrees to the side of the face so that exactly one half of the face is fully illuminated and the other half is in deep shadow, with a sharp vertical line of contrast running down the center of the face. Preserve the subject identity, pose and all other elements. Only change the lighting.",
        "脸部一分为二，一半亮一半暗，极具戏剧性"
    ),
    LightingStyle(
        4, "高调光", "High Key",
        "Relight this portrait in high-key style. Bright, even, soft lighting with minimal shadows, high overall exposure, clean bright background if possible, soft gradual falloff. Keep skin tones natural and preserve the exact subject identity, pose, expression and clothing. Only change lighting and overall brightness.",
        "明亮干净，阴影极少，适合清新风格"
    ),
    LightingStyle(
        5, "百叶窗光", "Venetian Blinds",
        "Relight this portrait as if light is coming through Venetian blinds. Create distinct horizontal striped light and shadow patterns falling across the face and body. The light should be directional and somewhat hard. Preserve subject identity, pose, clothing and background structure. Only add the striped lighting effect.",
        "水平条纹光影，电影感强烈"
    ),
    LightingStyle(
        6, "顶部硬光", "Hard Top Light",
        "Relight this portrait with a hard light source directly overhead (top light). Create strong downward shadows under the eyes, nose and chin, high contrast, slightly dramatic and intense mood. Preserve the subject's face, identity, pose and clothing exactly. Only change the lighting direction and quality.",
        "正上方硬光，眼窝鼻下阴影重，压迫感强"
    ),
    LightingStyle(
        7, "低调光", "Low Key",
        "Relight this portrait in low-key style. Predominantly dark image with selective illumination on the face, deep rich shadows, high contrast, moody cinematic atmosphere. Keep facial features clearly readable on the lit areas. Preserve identity, pose and clothing. Only change lighting and overall exposure.",
        "大面积暗部，局部高光，氛围感强"
    ),
    LightingStyle(
        8, "直闪", "Direct Flash",
        "Relight this portrait with the look of on-camera direct flash. Harsh frontal light, sharp shadows slightly behind the subject, possible mild red-eye or specular highlights on skin, high contrast and slightly flat frontal illumination typical of camera flash. Preserve the exact subject and pose. Only change the lighting character.",
        "相机直闪效果，硬、正面、略显生硬"
    ),
    LightingStyle(
        9, "斑驳光", "Dappled Light",
        "Relight this portrait with natural dappled light, as if sunlight is filtering through leaves or a lattice, creating soft irregular patches of light and shadow across the face and body. Warm natural color temperature. Preserve subject identity, pose and clothing. Only change the lighting pattern.",
        "树叶缝隙光，自然不规则光斑"
    ),
    LightingStyle(
        10, "阴天柔光", "Overcast Soft Light",
        "Relight this portrait with soft, diffused overcast daylight. Extremely soft shadows, even illumination from a large sky-like source, cool-neutral color temperature, gentle and flattering. Preserve the subject's identity, expression, pose and all details. Only change the lighting quality.",
        "阴天大软光，阴影极柔，适合人像"
    ),
    LightingStyle(
        11, "黄金时刻", "Golden Hour",
        "Relight this portrait with warm golden hour sunlight. Low-angle warm orange-gold light from the side or slightly behind, long soft shadows, beautiful skin glow, atmospheric warm tones. Preserve identity, pose, clothing and composition perfectly. Only change the lighting and color temperature.",
        "日落暖金光，低角度，皮肤透亮"
    ),
    LightingStyle(
        12, "钠灯", "Sodium Vapor",
        "Relight this portrait under sodium vapor street light. Strong orange-yellow monochromatic cast, somewhat harsh directional light typical of street lamps at night, high contrast. Preserve the subject identity and pose. Only change the lighting color and character to match sodium vapor lamps.",
        "街灯钠黄光，夜景橙黄色调"
    ),
    LightingStyle(
        13, "荧光灯", "Fluorescent",
        "Relight this portrait under fluorescent lighting. Cool, slightly greenish or bluish-white light, even but slightly flat illumination common in offices or stores, mild color cast. Preserve subject identity, pose and details. Only change the lighting quality and color temperature.",
        "办公室荧光灯，偏冷偏绿白"
    ),
    LightingStyle(
        14, "仅实用光", "Practicals Only",
        "Relight this portrait using only practical lights visible or implied in the scene (lamps, screens, windows, etc.). Motivated lighting, natural falloff, cinematic realistic indoor lighting without studio lights. Preserve the subject and environment. Only adjust lighting to feel motivated by practical sources.",
        "仅用场景内实际光源，电影写实"
    ),
    LightingStyle(
        15, "烛光", "Candle Light",
        "Relight this portrait with warm candle light. Soft flickering warm orange glow from below or the side, intimate low light, gentle shadows, romantic atmosphere. Preserve the exact subject identity, pose and clothing. Only change the lighting to candle-like quality and color.",
        "温暖烛光，低角度橙黄，浪漫"
    ),
    LightingStyle(
        16, "火光", "Firelight",
        "Relight this portrait with firelight. Warm, dynamic orange-red light coming from below or the side as if from a campfire or fireplace, soft to medium hardness, strong warm color cast, dramatic and cozy. Preserve subject identity and pose. Only change lighting.",
        "篝火/壁炉火光，下方暖橙红"
    ),
    LightingStyle(
        17, "月光", "Moonlight",
        "Relight this portrait with cool moonlight. Soft blueish cool light from above or the side, low intensity, gentle shadows, ethereal night atmosphere. Preserve the subject's face, identity and pose exactly. Only change the lighting to moonlight character.",
        "清冷月光，蓝调，神秘夜景"
    ),
    LightingStyle(
        18, "手电筒", "Flashlight",
        "Relight this portrait as if illuminated by a handheld flashlight. Strong directional hard light from a close source, sharp falloff, high contrast, possible visible beam quality, investigative or tense mood. Preserve identity and pose. Only change the lighting.",
        "手电硬光，近距离强方向性"
    ),
    LightingStyle(
        19, "底光", "Underlighting",
        "Relight this portrait with underlighting (light from below). Light source placed low in front of or under the face, casting upward shadows, dramatic and slightly unsettling or theatrical effect. Preserve the subject's identity, expression and pose. Only change the lighting direction.",
        "下方打光，阴影上翻，戏剧/恐怖感"
    ),
    LightingStyle(
        20, "红色应急灯", "Red Emergency",
        "Relight this portrait with red emergency lighting. Strong red monochromatic light, high contrast, urgent or dystopian atmosphere, as if from emergency exit or warning lights. Preserve the subject identity and pose completely. Only change the lighting color and intensity.",
        "红色应急灯，单色红光，紧张感"
    ),
    LightingStyle(
        21, "闪电", "Lightning Flash",
        "Relight this portrait with a sudden lightning flash. Extremely hard, brief, cool-white intense light from above or the side, very high contrast, dramatic shadows frozen in a flash. Preserve subject identity and pose. Only change the lighting to a lightning-strike look.",
        "闪电瞬间硬白光，极高反差"
    ),
    LightingStyle(
        22, "逆光剪影", "Backlit Silhouette",
        "Relight this portrait as a backlit silhouette. Strong light source behind the subject, face and body mostly in silhouette or very low detail, rim of light around the edges of hair and shoulders, dramatic outline. Preserve the pose and overall shape. Only change lighting to create silhouette effect.",
        "强逆光，人物成剪影，轮廓光"
    ),
    LightingStyle(
        23, "轮廓光", "Rim Light",
        "Relight this portrait with strong rim lighting. Light from behind and slightly to the side creating a bright outline along the hair, shoulders and face edge, separating the subject from the background, while the front remains moderately lit or slightly darker. Preserve identity and pose. Only change lighting.",
        "背后轮廓光，勾边分离背景"
    ),
    LightingStyle(
        24, "彩色凝胶", "Colored Gels",
        "Relight this portrait using colored gels on the lights. Creative multi-color lighting (for example cyan and magenta, or blue and orange), dramatic complementary or contrasting color casts on different sides of the face, cinematic gelled lighting look. Preserve the subject's identity, pose and clothing texture. Only change the lighting colors and mood.",
        "彩色滤色片，青品红/蓝橙等创意色光"
    )
)
