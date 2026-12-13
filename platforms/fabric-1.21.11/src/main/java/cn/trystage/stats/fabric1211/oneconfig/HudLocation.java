package cn.trystage.stats.fabric1211.oneconfig;

/**
 * 渲染器看到的 OneConfig HUD 视图：位置、尺寸、缩放、开关都从这边取，
 * 渲染层不直接依赖 OneConfig 的类，缺了这个模组时整块走老逻辑。
 */
public interface HudLocation {

    int x();

    int y();

    /** 把位置推回 OneConfig（启动时用配置里的坐标播种）。 */
    void setPosition(int x, int y);

    void size(int width, int height);

    /** 编辑器里那块框（含对齐换算）的左上角 X。 */
    float frameX();

    /** 编辑器里那块框（含对齐换算）的左上角 Y。 */
    float frameY();

    /** 框相对锚点的水平分量：0=左, 0.5=中, 1=右。 */
    float pivotX();

    /** 框相对锚点的垂直分量：0=上, 0.5=中, 1=下。 */
    float pivotY();

    /** 有效缩放（含 section 等因素）。 */
    float scale();

    /** 配置页那个"缩放"滑块的值，也就是 customScale。 */
    float rawScale();

    /** customScale 的别名，语义更直白。 */
    float configScale();

    /** 把 customScale 推给 OneConfig。 */
    void setScale(float scale);

    /** OneConfig 的文本缩放，叠在 customScale 之上。 */
    float textScale();

    /** OneConfig 的"文本阴影"开关。 */
    boolean textShadow();

    /** 编辑器拖角写下的静态宽度，没拖过就是 0。 */
    float frameW();

    /** 编辑器拖角写下的静态高度，没拖过就是 0。 */
    float frameH();

    boolean enabled();

    boolean ready();
}