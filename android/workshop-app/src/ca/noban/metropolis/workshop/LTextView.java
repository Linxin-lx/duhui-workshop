package ca.noban.metropolis.workshop;

import android.content.Context;
import android.widget.TextView;

/** 自动跟随应用内语言设置的 TextView。 */
public class LTextView extends TextView {
    public LTextView(Context c) { super(c); }
    @Override public void setText(CharSequence text, BufferType type) {
        super.setText(Lang.tr(getContext(), text), type);
    }
}
