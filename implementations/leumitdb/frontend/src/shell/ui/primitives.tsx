import * as RadixDialog from '@radix-ui/react-dialog'
import type {
  ButtonHTMLAttributes,
  CSSProperties,
  InputHTMLAttributes,
  LabelHTMLAttributes,
  ReactNode,
  SelectHTMLAttributes,
  TableHTMLAttributes,
} from 'react'
import { useEffect, useRef, useState } from 'react'
import './styles.css'

export type ShellPrimitiveVariant =
  | 'default'
  | 'primary'
  | 'secondary'
  | 'ghost'
  | 'destructive'
  | 'outline'
  | 'muted'

export type ShellPrimitiveSize = 'xs' | 'sm' | 'md' | 'toolbar' | 'icon'
export type ShellDensity = 'regular' | 'compact'

type PrimitiveClassOptions = {
  variant?: ShellPrimitiveVariant
  size?: ShellPrimitiveSize
  density?: ShellDensity
}

function cx(...classes: Array<string | false | null | undefined>) {
  return classes.filter(Boolean).join(' ')
}

function primitiveClass(baseClass: string, className?: string, options: PrimitiveClassOptions = {}) {
  const { variant = 'default', size = 'md', density = 'regular' } = options

  return cx(
    baseClass,
    `${baseClass}--${variant}`,
    `${baseClass}--${size}`,
    density === 'compact' && `${baseClass}--compact`,
    className,
  )
}

export type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement> &
  PrimitiveClassOptions & {
    commandId?: string
  }

export function Button({
  className,
  commandId,
  density,
  size,
  type = 'button',
  variant,
  ...props
}: ButtonProps) {
  const commandClassName = primitiveClass('ui-button', className, { density, size, variant })

  if (commandId) {
    return (
      <button
        className={commandClassName}
        data-command-id={commandId}
        data-testid="shell.command.button"
        type={type}
        {...props}
      />
    )
  }

  return <button className={commandClassName} type={type} {...props} />
}

export type IconButtonProps = Omit<ButtonProps, 'size'> & {
  label: string
}

export function IconButton({ children, label, title, ...props }: IconButtonProps) {
  return (
    <Button aria-label={label} size="icon" title={title ?? label} {...props}>
      {children}
    </Button>
  )
}

export type DialogProps = {
  children?: ReactNode
  className?: string
  closeDisabled?: boolean
  closeLabel?: string
  contentClassName?: string
  'data-testid'?: string
  'data-operation-testid'?: string
  description?: ReactNode
  footer?: ReactNode
  modal?: boolean
  onOpenChange?: (open: boolean) => void
  open: boolean
  title: ReactNode
}

export function Dialog({
  children,
  className,
  closeDisabled = false,
  closeLabel = 'Close dialog',
  contentClassName,
  'data-testid': dataTestId,
  'data-operation-testid': dataOperationTestId,
  description,
  footer,
  modal = true,
  onOpenChange,
  open,
  title,
}: DialogProps) {
  const dialogTestIdProps = {
    ...(dataTestId ? { 'data-testid': dataTestId } : {}),
    ...(dataOperationTestId ? { 'data-operation-testid': dataOperationTestId } : {}),
  }

  return (
    <RadixDialog.Root modal={modal} onOpenChange={onOpenChange} open={open}>
      <div className={cx('ui-dialogOverlay', className)} data-modal={modal ? 'true' : 'false'}>
        <RadixDialog.Overlay className="ui-dialogOverlay__backdrop" />
        <RadixDialog.Content
          aria-modal={modal}
          className={cx('ui-dialogContent', contentClassName)}
          {...dialogTestIdProps}
        >
          <header className="ui-dialogContent__header">
            <div className="ui-dialogContent__heading">
              <RadixDialog.Title className="ui-dialogContent__title">{title}</RadixDialog.Title>
              {description ? (
                <RadixDialog.Description className="ui-dialogContent__description">
                  {description}
                </RadixDialog.Description>
              ) : null}
            </div>
            {closeDisabled ? (
              <Button aria-label={closeLabel} disabled size="sm" variant="secondary">
                Close
              </Button>
            ) : (
              <RadixDialog.Close asChild>
                <Button aria-label={closeLabel} size="sm" variant="secondary">
                  Close
                </Button>
              </RadixDialog.Close>
            )}
          </header>
          <div className="ui-dialogContent__body">{children}</div>
          {footer ? <footer className="ui-dialogContent__footer">{footer}</footer> : null}
        </RadixDialog.Content>
      </div>
    </RadixDialog.Root>
  )
}

export type ToolbarProps = {
  'aria-label': string
  children?: ReactNode
  className?: string
  density?: ShellDensity
}

export function Toolbar({ children, className, density = 'regular', ...props }: ToolbarProps) {
  return (
    <div className={cx('ui-toolbar', density === 'compact' && 'ui-toolbar--compact', className)} role="toolbar" {...props}>
      {children}
    </div>
  )
}

export type InputProps = InputHTMLAttributes<HTMLInputElement> &
  Pick<PrimitiveClassOptions, 'density'> & {
    label?: ReactNode
    labelProps?: LabelHTMLAttributes<HTMLLabelElement>
  }

export function Input({ className, density = 'regular', label, labelProps, ...props }: InputProps) {
  const input = (
    <input className={cx('ui-input', density === 'compact' && 'ui-input--compact', className)} {...props} />
  )

  if (!label) {
    return input
  }

  return (
    <label className="ui-field" {...labelProps}>
      <span className="ui-field__label">{label}</span>
      {input}
    </label>
  )
}

export type SelectOption = {
  disabled?: boolean
  label: string
  value: string
}

export type SelectProps = Omit<SelectHTMLAttributes<HTMLSelectElement>, 'children'> &
  Pick<PrimitiveClassOptions, 'density'> & {
    label?: ReactNode
    labelProps?: LabelHTMLAttributes<HTMLLabelElement>
    options: SelectOption[]
    placeholder?: string
  }

export function Select({
  className,
  density = 'regular',
  label,
  labelProps,
  options,
  placeholder,
  ...props
}: SelectProps) {
  const select = (
    <select className={cx('ui-select', density === 'compact' && 'ui-select--compact', className)} {...props}>
      {placeholder ? <option value="">{placeholder}</option> : null}
      {options.map((option) => (
        <option disabled={option.disabled} key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
    </select>
  )

  if (!label) {
    return select
  }

  return (
    <label className="ui-field" {...labelProps}>
      <span className="ui-field__label">{label}</span>
      {select}
    </label>
  )
}

export type CheckboxProps = Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> & {
  label?: ReactNode
}

export function Checkbox({ className, label, ...props }: CheckboxProps) {
  return (
    <label className={cx('ui-choice', className)}>
      <input className="ui-choice__control" type="checkbox" {...props} />
      {label ? <span>{label}</span> : null}
    </label>
  )
}

export type SwitchProps = Omit<ButtonHTMLAttributes<HTMLButtonElement>, 'onChange'> & {
  checked?: boolean
  defaultChecked?: boolean
  label?: ReactNode
  onCheckedChange?: (checked: boolean) => void
}

export function Switch({
  checked,
  className,
  defaultChecked,
  label,
  onCheckedChange,
  onClick,
  type = 'button',
  ...props
}: SwitchProps) {
  const [uncontrolledChecked, setUncontrolledChecked] = useState(defaultChecked ?? false)
  const isChecked = checked ?? uncontrolledChecked

  return (
    <button
      aria-checked={isChecked}
      className={cx('ui-switch', isChecked && 'ui-switch--checked', className)}
      onClick={(event) => {
        onClick?.(event)
        if (!event.defaultPrevented) {
          const nextChecked = !isChecked
          if (checked == null) {
            setUncontrolledChecked(nextChecked)
          }
          onCheckedChange?.(nextChecked)
        }
      }}
      role="switch"
      type={type}
      {...props}
    >
      <span className="ui-switch__track" aria-hidden="true">
        <span className="ui-switch__thumb" />
      </span>
      {label ? <span className="ui-switch__label">{label}</span> : null}
    </button>
  )
}

export type TabItem = {
  content: ReactNode
  disabled?: boolean
  id: string
  label: ReactNode
}

export type TabsProps = {
  activeId?: string
  className?: string
  defaultActiveId?: string
  items: TabItem[]
  label: string
  onActiveChange?: (id: string) => void
}

export function Tabs({ activeId, className, defaultActiveId, items, label, onActiveChange }: TabsProps) {
  const [uncontrolledActiveId, setUncontrolledActiveId] = useState(defaultActiveId ?? items[0]?.id)
  const selectedId = activeId ?? uncontrolledActiveId
  const selectedItem = items.find((item) => item.id === selectedId)

  return (
    <div className={cx('ui-tabs', className)}>
      <div aria-label={label} className="ui-tabs__list" role="tablist">
        {items.map((item) => (
          <button
            aria-controls={`${item.id}-panel`}
            aria-selected={item.id === selectedId}
            className={cx('ui-tabs__tab', item.id === selectedId && 'ui-tabs__tab--active')}
            disabled={item.disabled}
            data-tab-id={item.id}
            data-testid="shell.tab"
            id={`${item.id}-tab`}
            key={item.id}
            onClick={() => {
              if (activeId == null) {
                setUncontrolledActiveId(item.id)
              }
              onActiveChange?.(item.id)
            }}
            role="tab"
            type="button"
          >
            {item.label}
          </button>
        ))}
      </div>
      {selectedItem ? (
        <div
          aria-labelledby={`${selectedItem.id}-tab`}
          className="ui-tabs__panel"
          id={`${selectedItem.id}-panel`}
          role="tabpanel"
        >
          {selectedItem.content}
        </div>
      ) : null}
    </div>
  )
}

export type ProgressProps = {
  className?: string
  label?: string
  max?: number
  value?: number
}

export function Progress({ className, label, max = 100, value }: ProgressProps) {
  const percent = value == null ? undefined : Math.max(0, Math.min(100, (value / max) * 100))

  return (
    <div
      aria-label={label}
      aria-valuemax={max}
      aria-valuemin={0}
      aria-valuenow={value}
      className={cx('ui-progress', value == null && 'ui-progress--indeterminate', className)}
      role="progressbar"
    >
      <span className="ui-progress__bar" style={{ width: percent == null ? undefined : `${percent}%` }} />
    </div>
  )
}

export type TableColumn<TRow> = {
  header: ReactNode
  id: string
  render?: (row: TRow) => ReactNode
  value?: keyof TRow
}

export type TableProps<TRow> = Omit<TableHTMLAttributes<HTMLTableElement>, 'children'> & {
  columns: Array<TableColumn<TRow>>
  emptyState?: ReactNode
  getRowId: (row: TRow, index: number) => string
  rows: TRow[]
}

export function Table<TRow extends object>({
  className,
  columns,
  emptyState,
  getRowId,
  rows,
  ...props
}: TableProps<TRow>) {
  return (
    <div className="ui-tableFrame">
      <table className={cx('ui-table', className)} {...props} data-testid="shell.table">
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column.id} scope="col">
                {column.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, rowIndex) => {
            const rowId = getRowId(row, rowIndex)

            return (
              <tr data-row-id={rowId} data-testid="shell.table.row" key={rowId}>
                {columns.map((column) => (
                  <td data-column-id={column.id} data-row-id={rowId} data-testid="shell.table.cell" key={column.id}>
                    {column.render
                      ? column.render(row)
                      : String((row as Record<string, unknown>)[String(column.value ?? column.id)] ?? '')}
                  </td>
                ))}
              </tr>
            )
          })}
        </tbody>
      </table>
      {rows.length === 0 && emptyState ? <div className="ui-tableFrame__empty">{emptyState}</div> : null}
    </div>
  )
}


export type DataTableProps<TRow extends object> = TableProps<TRow> & {
  caption?: ReactNode
}

export function DataTable<TRow extends object>({ caption, className, ...props }: DataTableProps<TRow>) {
  return (
    <div className="ui-dataTableFrame">
      {caption ? <div className="ui-dataTableFrame__caption">{caption}</div> : null}
      <Table className={cx('ui-dataTable', className)} {...props} />
    </div>
  )
}

export type DropdownMenuItem = {
  disabled?: boolean
  id: string
  label: ReactNode
  onSelect: () => void
  title?: string
  variant?: 'default' | 'destructive'
}

export type DropdownMenuProps = {
  items: DropdownMenuItem[]
  label: string
}

export function DropdownMenu({ items, label }: DropdownMenuProps) {
  const [isOpen, setIsOpen] = useState(false)
  const rootRef = useRef<HTMLDivElement | null>(null)

  useEffect(() => {
    if (!isOpen) return undefined

    const onDocumentClick = (event: MouseEvent) => {
      if (event.target instanceof Node && !rootRef.current?.contains(event.target)) {
        setIsOpen(false)
      }
    }

    document.addEventListener('click', onDocumentClick)
    return () => document.removeEventListener('click', onDocumentClick)
  }, [isOpen])

  return (
    <div className="ui-dropdownMenu" ref={rootRef}>
      <Button
        aria-expanded={isOpen}
        aria-haspopup="menu"
        data-testid="shell.dropdownMenu.trigger"
        onClick={() => setIsOpen((current) => !current)}
        size="sm"
        variant="secondary"
      >
        {label}
      </Button>
      {isOpen ? (
        <div className="ui-dropdownMenu__content" data-testid="shell.dropdownMenu.content" role="menu">
          {items.map((item) => (
            <Button
              className={item.variant === 'destructive' ? 'ui-dropdownMenu__item--destructive' : undefined}
              data-command-id={item.id}
              data-testid="shell.command.button"
              disabled={item.disabled}
              key={item.id}
              onClick={() => {
                if (item.disabled) return
                item.onSelect()
                setIsOpen(false)
              }}
              role="menuitem"
              size="sm"
              title={item.title}
              variant="ghost"
            >
              {item.label}
            </Button>
          ))}
        </div>
      ) : null}
    </div>
  )
}

export type TreeNode = {
  children?: TreeNode[]
  disabled?: boolean
  id: string
  label: ReactNode
}

export type TreeProps = {
  className?: string
  label: string
  nodes: TreeNode[]
  onSelect?: (id: string) => void
  selectedId?: string
}

function TreeItems({ nodes, onSelect, selectedId }: Omit<TreeProps, 'className' | 'label'>) {
  return (
    <ul className="ui-tree__group" role="group">
      {nodes.map((node) => (
        <li
          aria-disabled={node.disabled && !node.children?.length ? true : undefined}
          aria-selected={node.id === selectedId}
          className={cx('ui-tree__item', node.id === selectedId && 'ui-tree__item--selected')}
          data-node-id={node.id}
          data-testid="shell.tree.row"
          key={node.id}
          role="treeitem"
        >
          <button
            data-node-id={node.id}
            data-testid="shell.tree.node"
            disabled={node.disabled}
            onClick={() => onSelect?.(node.id)}
            type="button"
          >
            {node.label}
          </button>
          {node.children?.length ? <TreeItems nodes={node.children} onSelect={onSelect} selectedId={selectedId} /> : null}
        </li>
      ))}
    </ul>
  )
}

export function Tree({ className, label, nodes, onSelect, selectedId }: TreeProps) {
  return (
    <div aria-label={label} className={cx('ui-tree', className)} role="tree">
      <TreeItems nodes={nodes} onSelect={onSelect} selectedId={selectedId} />
    </div>
  )
}

export type SplitPaneProps = {
  className?: string
  direction?: 'horizontal' | 'vertical'
  first: ReactNode
  firstSize?: string
  second: ReactNode
  separatorLabel?: string
}

export function SplitPane({
  className,
  direction = 'horizontal',
  first,
  firstSize = 'minmax(12rem, 18rem)',
  second,
  separatorLabel = 'Resize panes',
}: SplitPaneProps) {
  const style =
    direction === 'horizontal'
      ? ({ '--ui-split-first': firstSize } as CSSProperties)
      : ({ '--ui-split-first-block': firstSize } as CSSProperties)

  return (
    <div className={cx('ui-splitPane', `ui-splitPane--${direction}`, className)} style={style}>
      <div className="ui-splitPane__pane">{first}</div>
      <Separator aria-label={separatorLabel} orientation={direction === 'horizontal' ? 'vertical' : 'horizontal'} />
      <div className="ui-splitPane__pane">{second}</div>
    </div>
  )
}

export type TooltipProps = {
  children: ReactNode
  className?: string
  content: string
}

export function Tooltip({ children, className, content }: TooltipProps) {
  return (
    <span className={cx('ui-tooltip', className)} title={content}>
      {children}
    </span>
  )
}

export type SeparatorProps = {
  'aria-label'?: string
  className?: string
  orientation?: 'horizontal' | 'vertical'
}

export function Separator({ className, orientation = 'horizontal', ...props }: SeparatorProps) {
  return (
    <div
      aria-orientation={orientation}
      className={cx('ui-separator', `ui-separator--${orientation}`, className)}
      role="separator"
      {...props}
    />
  )
}
