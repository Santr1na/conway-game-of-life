package g424.klokov.conwaysgameoflife;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class GameOfLifeView extends View {
    private int cols = 10;
    private int rows = 10;
    private boolean[] cells;
    private final Paint cellAlivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cellDeadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean editMode = false;
    private Runnable onCellsChanged;
    private boolean dragging;
    private int lastCellX = -1;
    private int lastCellY = -1;

    public GameOfLifeView(Context context) {
        super(context);
        init();
    }

    public GameOfLifeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GameOfLifeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        cellAlivePaint.setColor(ContextCompat.getColor(getContext(), R.color.cell_alive));
        cellDeadPaint.setColor(ContextCompat.getColor(getContext(), R.color.cell_dead));
        gridPaint.setColor(ContextCompat.getColor(getContext(), R.color.grid_line));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f);
    }

    public void setSize(int cols, int rows) {
        this.cols = Math.max(1, cols);
        this.rows = Math.max(1, rows);
        int n = this.cols * this.rows;
        if (cells == null || cells.length != n) {
            cells = new boolean[n];
        }
        invalidate();
    }

    public void setCells(String cellsStr) {
        if (cells == null) return;
        int n = Math.min(cells.length, cellsStr != null ? cellsStr.length() : 0);
        for (int i = 0; i < n; i++) {
            cells[i] = cellsStr.charAt(i) == '1';
        }
        for (int i = n; i < cells.length; i++) {
            cells[i] = false;
        }
        invalidate();
    }

    public String getCellsString() {
        if (cells == null) return "";
        StringBuilder sb = new StringBuilder(cells.length);
        for (boolean b : cells) sb.append(b ? '1' : '0');
        return sb.toString();
    }

    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
    }

    public boolean getEditMode() {
        return editMode;
    }

    public void setOnCellsChanged(Runnable onCellsChanged) {
        this.onCellsChanged = onCellsChanged;
    }

    public void step() {
        if (cells == null || cells.length == 0) return;
        int n = cols * rows;
        boolean[] next = new boolean[n];
        for (int i = 0; i < n; i++) {
            int x = i % cols;
            int y = i / cols;
            int neighbors = countNeighbors(x, y);
            if (cells[i]) {
                next[i] = neighbors == 2 || neighbors == 3;
            } else {
                next[i] = neighbors == 3;
            }
        }
        cells = next;
        invalidate();
        if (onCellsChanged != null) onCellsChanged.run();
    }

    private int countNeighbors(int cx, int cy) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = (cx + dx + cols) % cols;
                int ny = (cy + dy + rows) % rows;
                if (cells[ny * cols + nx]) count++;
            }
        }
        return count;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (cells == null || cols <= 0 || rows <= 0) return;
        int w = getWidth();
        int h = getHeight();
        float cellW = (float) w / cols;
        float cellH = (float) h / rows;
        float size = Math.min(cellW, cellH);
        float offsetX = (w - size * cols) / 2f;
        float offsetY = (h - size * rows) / 2f;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float left = offsetX + x * size;
                float top = offsetY + y * size;
                canvas.drawRect(left, top, left + size, top + size, cells[y * cols + x] ? cellAlivePaint : cellDeadPaint);
                canvas.drawRect(left, top, left + size, top + size, gridPaint);
            }
        }
    }

    private void getGridParams(float[] outOffsetX, float[] outOffsetY, float[] outSize) {
        int w = getWidth();
        int h = getHeight();
        float cellW = (float) w / cols;
        float cellH = (float) h / rows;
        float size = Math.min(cellW, cellH);
        outOffsetX[0] = (w - size * cols) / 2f;
        outOffsetY[0] = (h - size * rows) / 2f;
        outSize[0] = size;
    }

    private boolean touchToCell(float touchX, float touchY, int[] outCell) {
        float[] ox = new float[1], oy = new float[1], size = new float[1];
        getGridParams(ox, oy, size);
        int x = (int) ((touchX - ox[0]) / size[0]);
        int y = (int) ((touchY - oy[0]) / size[0]);
        if (x >= 0 && x < cols && y >= 0 && y < rows) {
            outCell[0] = x;
            outCell[1] = y;
            return true;
        }
        return false;
    }

    private void fillLine(int x0, int y0, int x1, int y1) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) + 1;
        for (int s = 0; s <= steps; s++) {
            float t = (steps == 0) ? 1f : (float) s / steps;
            int x = Math.round(x0 + t * (x1 - x0));
            int y = Math.round(y0 + t * (y1 - y0));
            if (x >= 0 && x < cols && y >= 0 && y < rows) {
                cells[y * cols + x] = true;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (cells == null) return super.onTouchEvent(event);
        int[] cell = new int[2];

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (touchToCell(event.getX(), event.getY(), cell)) {
                    int i = cell[1] * cols + cell[0];
                    cells[i] = !cells[i];
                    dragging = true;
                    lastCellX = cell[0];
                    lastCellY = cell[1];
                    invalidate();
                    if (onCellsChanged != null) onCellsChanged.run();
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging) return true;
                if (!touchToCell(event.getX(), event.getY(), cell)) return true;
                int cx = cell[0], cy = cell[1];
                fillLine(lastCellX, lastCellY, cx, cy);
                lastCellX = cx;
                lastCellY = cy;
                invalidate();
                if (onCellsChanged != null) onCellsChanged.run();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                lastCellX = -1;
                lastCellY = -1;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }
}
