import { NOTE_COLORS } from '../utils/colors';

function ColorPicker({ value, onChange }) {
  return (
    <div className="color-picker" role="radiogroup" aria-label="Note colour">
      {NOTE_COLORS.map((color) => (
        <button
          key={color.value}
          type="button"
          role="radio"
          aria-checked={value === color.value}
          title={color.name}
          className={value === color.value ? 'swatch selected' : 'swatch'}
          style={{ background: color.value }}
          onClick={() => onChange(color.value)}
        />
      ))}
    </div>
  );
}

export default ColorPicker;
