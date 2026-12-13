package com.ali.toast;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
  private static final String DEFAULT_MESSAGE = "𒅒𝐀𝐋𝐈 𝐀𝐋-𝐃𝐀𝐋𝐓𝐎𝐔𝐍𝐈𒅒";

  private EditText messageInput, radiusInput, strokeInput;
  private Spinner backgroundSpinner, shapeSpinner, textColorSpinner;
  private Spinner fillSpinner, strokeColorSpinner, positionSpinner;
  private TextView codeView;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);

    messageInput = (EditText) findViewById(R.id.et_message);
    radiusInput = (EditText) findViewById(R.id.et_corner_radius);
    strokeInput = (EditText) findViewById(R.id.et_stroke_width);
    backgroundSpinner = (Spinner) findViewById(R.id.sp_background_color);
    shapeSpinner = (Spinner) findViewById(R.id.sp_shape);
    textColorSpinner = (Spinner) findViewById(R.id.sp_text_color);
    fillSpinner = (Spinner) findViewById(R.id.sp_fill_type);
    strokeColorSpinner = (Spinner) findViewById(R.id.sp_stroke_color);
    positionSpinner = (Spinner) findViewById(R.id.sp_position);
    codeView = (TextView) findViewById(R.id.tv_code);
    Button previewButton = (Button) findViewById(R.id.btn_preview);
    Button copyButton = (Button) findViewById(R.id.btn_copy);

    setItems(backgroundSpinner, "White", "Black", "Blue", "Red");
    setItems(shapeSpinner, "Rectangle", "Oval", "Ring", "Line");
    setItems(textColorSpinner, "Black", "White", "Yellow", "Green");
    setItems(fillSpinner, "Solid", "Gradient");
    setItems(strokeColorSpinner, "Yellow", "Black", "White", "Blue");
    setItems(positionSpinner, "Center", "Top", "Bottom", "Left", "Right");

    previewButton.setOnClickListener(new View.OnClickListener() {
      @Override
      public void onClick(View v) {
        previewToast();
      }
    });
    copyButton.setOnClickListener(new View.OnClickListener() {
      @Override
      public void onClick(View v) {
        copyCode();
      }
    });
    generateCode();
  }

  private void setItems(Spinner spinner, String... items) {
    ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_item, items);
    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
    spinner.setAdapter(adapter);
  }

  private static String selected(Spinner spinner) {
    return spinner.getSelectedItem().toString();
  }

  private String message() {
    String text = messageInput.getText().toString();
    return text.isEmpty() ? DEFAULT_MESSAGE : text;
  }

  private float radius() {
    try {
      return Float.parseFloat(radiusInput.getText().toString());
    } catch (NumberFormatException e) {
      return 8f;
    }
  }

  private int strokeWidth() {
    try {
      return Integer.parseInt(strokeInput.getText().toString());
    } catch (NumberFormatException e) {
      return 2;
    }
  }

  private static int colorOf(String name) {
    switch (name) {
      case "Black":
        return Color.BLACK;
      case "Blue":
        return Color.BLUE;
      case "Red":
        return Color.RED;
      case "Yellow":
        return Color.YELLOW;
      case "Green":
        return Color.GREEN;
      default:
        return Color.WHITE;
    }
  }

  private static int shapeOf(String name) {
    switch (name) {
      case "Oval":
        return GradientDrawable.OVAL;
      case "Line":
        return GradientDrawable.LINE;
      case "Ring":
        return GradientDrawable.RING;
      default:
        return GradientDrawable.RECTANGLE;
    }
  }

  /** {gravity, xOffset, yOffset} */
  private static int[] positionOf(String name) {
    switch (name) {
      case "Top":
        return new int[] { Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 100 };
      case "Bottom":
        return new int[] { Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 100 };
      case "Left":
        return new int[] { Gravity.LEFT | Gravity.CENTER_VERTICAL, 50, 0 };
      case "Right":
        return new int[] { Gravity.RIGHT | Gravity.CENTER_VERTICAL, 50, 0 };
      default:
        return new int[] { Gravity.CENTER, 0, 0 };
    }
  }

  private void previewToast() {
    GradientDrawable background = new GradientDrawable();
    background.setShape(shapeOf(selected(shapeSpinner)));
    background.setCornerRadius(radius());
    int color = colorOf(selected(backgroundSpinner));
    if (selected(fillSpinner).equals("Gradient")) {
      background.setColors(new int[] { color, Color.TRANSPARENT });
      background.setGradientType(GradientDrawable.LINEAR_GRADIENT);
    } else {
      background.setColor(color);
    }
    background.setStroke(strokeWidth(), colorOf(selected(strokeColorSpinner)));
    // Own view: text toasts have no getView() on Android 11+ (targetSdk 30+)
    TextView text = new TextView(this);
    text.setText(message());
    text.setTextColor(colorOf(selected(textColorSpinner)));
    text.setGravity(Gravity.CENTER);
    text.setPadding(32, 20, 32, 20);
    text.setBackground(background);

    Toast toast = new Toast(getApplicationContext());
    toast.setDuration(Toast.LENGTH_LONG);
    toast.setView(text);
    int[] position = positionOf(selected(positionSpinner));
    toast.setGravity(position[0], position[1], position[2]);
    toast.show();
    generateCode();
  }

  private static String hex(int value) {
    return value < 0 ? "-0x" + Long.toHexString(-(long) value) : "0x" + Integer.toHexString(value);
  }

  private static String escape(String s) {
    return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
  }

  /** Smali snippet (needs .locals 8 or more, p0 = Context). */
  private void generateCode() {
    String draw = "Landroid/graphics/drawable/GradientDrawable;";
    int color = colorOf(selected(backgroundSpinner));
    int[] position = positionOf(selected(positionSpinner));
    StringBuilder s = new StringBuilder();

    String tv = "Landroid/widget/TextView;";
    s.append("new-instance v1, ").append(tv).append("\n").append("invoke-direct {v1, p0}, ")
        .append(tv).append("-><init>(Landroid/content/Context;)V\n").append("const-string v2, \"")
        .append(escape(message())).append("\"\n").append("invoke-virtual {v1, v2}, ").append(tv)
        .append("->setText(Ljava/lang/CharSequence;)V\n").append("const v2, ")
        .append(hex(colorOf(selected(textColorSpinner)))).append("\n")
        .append("invoke-virtual {v1, v2}, ").append(tv).append("->setTextColor(I)V\n")
        .append("const/16 v2, 0x11\n").append("invoke-virtual {v1, v2}, ").append(tv)
        .append("->setGravity(I)V\n").append("const/16 v2, 0x20\n").append("const/16 v3, 0x14\n")
        .append("invoke-virtual {v1, v2, v3, v2, v3}, ").append(tv)
        .append("->setPadding(IIII)V\n\n").append("new-instance v2, ").append(draw).append("\n")
        .append("invoke-direct {v2}, ").append(draw).append("-><init>()V\n\n")
        .append("const/4 v4, ").append(hex(shapeOf(selected(shapeSpinner)))).append("\n")
        .append("invoke-virtual {v2, v4}, ").append(draw).append("->setShape(I)V\n\n")
        .append("const v4, ").append(hex(Float.floatToIntBits(radius()))).append("    # float ")
        .append(radius()).append("\n").append("invoke-virtual {v2, v4}, ").append(draw)
        .append("->setCornerRadius(F)V\n\n");

    if (selected(fillSpinner).equals("Gradient")) {
      s.append("const/4 v4, 0x2\n").append("new-array v5, v4, [I\n").append("const v6, ")
          .append(hex(color)).append("\n").append("const/4 v7, 0x0\n").append("aput v6, v5, v7\n")
          .append("const/4 v6, 0x0\n").append("const/4 v7, 0x1\n").append("aput v6, v5, v7\n")
          .append("invoke-virtual {v2, v5}, ").append(draw).append("->setColors([I)V\n")
          .append("const/4 v4, 0x0\n").append("invoke-virtual {v2, v4}, ").append(draw)
          .append("->setGradientType(I)V\n\n");
    } else {
      s.append("const v4, ").append(hex(color)).append("\n").append("invoke-virtual {v2, v4}, ")
          .append(draw).append("->setColor(I)V\n\n");
    }

    s.append("const v4, ").append(hex(colorOf(selected(strokeColorSpinner)))).append("\n")
        .append("const v5, ").append(hex(strokeWidth())).append("\n")
        .append("invoke-virtual {v2, v5, v4}, ").append(draw).append("->setStroke(II)V\n\n")
        .append(
            "invoke-virtual {v1, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n\n")
        .append("new-instance v0, Landroid/widget/Toast;\n")
        .append(
            "invoke-direct {v0, p0}, Landroid/widget/Toast;-><init>(Landroid/content/Context;)V\n")
        .append("const/4 v3, 0x1\n")
        .append("invoke-virtual {v0, v3}, Landroid/widget/Toast;->setDuration(I)V\n")
        .append(
            "invoke-virtual {v0, v1}, Landroid/widget/Toast;->setView(Landroid/view/View;)V\n\n")
        .append("const v3, ").append(hex(position[0])).append("\n").append("const v4, ")
        .append(hex(position[1])).append("\n").append("const v5, ").append(hex(position[2]))
        .append("\n")
        .append("invoke-virtual {v0, v3, v4, v5}, Landroid/widget/Toast;->setGravity(III)V\n\n")
        .append("invoke-virtual {v0}, Landroid/widget/Toast;->show()V");

    codeView.setText(s.toString());
  }

  private void copyCode() {
    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
    clipboard.setPrimaryClip(ClipData.newPlainText("Toast Code", codeView.getText().toString()));
    Toast.makeText(this, "Code copied to clipboard!", Toast.LENGTH_SHORT).show();
  }
}
