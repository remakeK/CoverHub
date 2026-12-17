import { useEffect, useId, useRef } from 'react'

export default function ConfirmDialog({
  title, children, confirmLabel, onCancel, onConfirm,
  variant, titleIcon, confirmIcon, returnFocus,
}) {
  const dialog = useRef(null)
  const headingId = useId()
  const descriptionId = useId()

  useEffect(() => {
    const element = dialog.current
    const trigger = returnFocus?.current ?? document.activeElement
    element.showModal()
    return () => {
      element.close()
      if (trigger instanceof HTMLElement && trigger.isConnected) trigger.focus()
    }
  }, [returnFocus])

  return (
    <dialog className="confirm-dialog" data-variant={variant} ref={dialog}
      aria-labelledby={headingId} aria-describedby={descriptionId}
      onCancel={(event) => { event.preventDefault(); onCancel() }}>
      <h2 id={headingId} className="confirm-heading">
        {titleIcon && <span className="confirm-heading-icon">{titleIcon}</span>}
        {title}
      </h2>
      <div id={descriptionId} className="confirm-message">{children}</div>
      <div className="confirm-actions">
        <button className="button" type="button" onClick={onCancel}>Отмена</button>
        <button className="button danger" type="button" onClick={onConfirm}>{confirmIcon}{confirmLabel}</button>
      </div>
    </dialog>
  )
}
