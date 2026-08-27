interface FlipSwitchProps {
  on: boolean;
  disabled?: boolean;
  onChange: (next: boolean) => void;
  ariaLabel?: string;
}

export function FlipSwitch({
  on,
  disabled = false,
  onChange,
  ariaLabel,
}: FlipSwitchProps) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={on}
      aria-label={ariaLabel}
      className={`flip-switch${on ? ' flip-switch--on' : ''}`}
      disabled={disabled}
      onClick={() => onChange(!on)}
    >
      <span className="flip-switch__knob" aria-hidden="true" />
      <span className="flip-switch__label" aria-hidden="true">
        {on ? 'ON' : 'OFF'}
      </span>
    </button>
  );
}
