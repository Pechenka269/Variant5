import React, { useEffect, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { request } from './api.js';
import './styles.css';

const eventTypes = {
  BIRTHDAY: { label: 'День рождения', name: 'Имя именинника', time: 'Время рождения', nameKey: 'name', timeKey: 'birthHour' },
  MEETING: { label: 'Встреча', name: 'Собеседник', time: 'Время начала', nameKey: 'person', timeKey: 'startTime' },
};

function EventForm({ event, busy, onSave, onCancel, formPanel }) {
  const [values, setValues] = useState(event ?? { type: 'MEETING', date: '', description: '' });
  const type = eventTypes[values.type];

  function setValue(key, value) {
    setValues(current => ({ ...current, [key]: value }));
  }

  return (
    <section className="panel" ref={formPanel} aria-labelledby="form-title" tabIndex={-1}>
      <h2 id="form-title">{event ? 'Изменить событие' : 'Новое событие'}</h2>
      <form className="event-form" onSubmit={submit => {
        submit.preventDefault();
        onSave(values);
      }}>
        <fieldset disabled={busy}>
          <label>Тип события
            <select value={values.type} onChange={change => setValue('type', change.target.value)}>
              {Object.entries(eventTypes).map(([key, { label }]) => <option key={key} value={key}>{label}</option>)}
            </select>
          </label>
          <div className="form-pair">
            <label>Дата
              <input required type="date" min="0001-01-01" max="9999-12-31"
                value={values.date} onChange={change => setValue('date', change.target.value)} />
            </label>
            <label>{type.time}
              <input maxLength={20} placeholder="18:00" value={values[type.timeKey] ?? ''}
                onChange={change => setValue(type.timeKey, change.target.value)} />
            </label>
          </div>
          <label>{type.name}
            <input required maxLength={255} value={values[type.nameKey] ?? ''}
              onChange={change => setValue(type.nameKey, change.target.value)} />
          </label>
          {values.type === 'BIRTHDAY' && (
            <label>Подарок
              <input maxLength={255} value={values.gift ?? ''} onChange={change => setValue('gift', change.target.value)} />
            </label>
          )}
          <label>Описание
            <textarea rows={3} value={values.description ?? ''} onChange={change => setValue('description', change.target.value)} />
          </label>
          <div className="actions">
            <button type="submit">{event ? 'Сохранить' : 'Добавить событие'}</button>
            {event && <button className="secondary" type="button" onClick={onCancel}>Отмена</button>}
          </div>
        </fieldset>
      </form>
    </section>
  );
}

function EventCard({ event, busy, onEdit, onDelete }) {
  const type = eventTypes[event.type];
  const time = event[type.timeKey];
  return (
    <li className="event-card">
      <div className="event-meta">
        <time dateTime={event.date}>{event.date}</time>
        {time && <span>{time}</span>}
        <span className={'type ' + event.type.toLowerCase()}>{type.label}</span>
      </div>
      <h3>{event[type.nameKey] || type.label}</h3>
      {event.description && <p>{event.description}</p>}
      {event.gift && <p><strong>Подарок</strong> {event.gift}</p>}
      <div className="actions">
        <button className="secondary" disabled={busy} onClick={() => onEdit(event)}>Изменить</button>
        <button className="secondary danger" disabled={busy} onClick={() => onDelete(event)}>Удалить</button>
      </div>
    </li>
  );
}

function App() {
  const [events, setEvents] = useState(null);
  const [busy, setBusy] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [dateFilter, setDateFilter] = useState('');
  const [filterInput, setFilterInput] = useState('');
  const [editing, setEditing] = useState(null);
  const [formKey, setFormKey] = useState(0);
  const formPanel = useRef(null);

  async function run(action) {
    setBusy(true);
    setError('');
    setNotice('');
    try {
      await action();
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  async function loadEvents(prefix) {
    const query = prefix ? '?datePrefix=' + encodeURIComponent(prefix) : '';
    setEvents(await request('/events' + query));
    setDateFilter(prefix);
  }

  useEffect(() => {
    run(() => loadEvents(''));
  }, []);

  function resetForm() {
    setEditing(null);
    setFormKey(key => key + 1);
  }

  function editEvent(event) {
    setEditing(event);
    setFormKey(key => key + 1);
    requestAnimationFrame(() => formPanel.current?.focus());
  }

  function saveEvent(values) {
    run(async () => {
      const updated = editing
        ? await request('/events/' + editing.id, 'PUT', values)
        : await request('/events', 'POST', values);
      setEvents(previous => [
        ...previous.filter(item => item.id !== updated.id),
        ...(updated.date.startsWith(dateFilter) ? [updated] : []),
      ].sort((a, b) => a.date.localeCompare(b.date) || a.id.localeCompare(b.id)));
      resetForm();
      setNotice(editing ? 'Изменения сохранены.' : 'Событие добавлено.');
    });
  }

  function deleteEvent(event) {
    const name = event[eventTypes[event.type].nameKey] || event.date;
    if (!window.confirm('Удалить событие «' + name + '»?')) {
      return;
    }
    run(async () => {
      await request('/events/' + event.id, 'DELETE');
      setEvents(previous => previous.filter(item => item.id !== event.id));
      if (editing?.id === event.id) {
        resetForm();
      }
      setNotice('Событие удалено.');
    });
  }

  return (
    <>
      <header className="header"><div className="wrap"><h1>Органайзер событий</h1></div></header>
      <main className="wrap">
        {error && <p className="message error" role="alert">{error}</p>}
        {notice && <p className="message" role="status">{notice}</p>}
        {events === null ? (
          busy ? <p role="status">Загружаем события…</p>
            : <button onClick={() => run(() => loadEvents(''))}>Повторить загрузку</button>
        ) : (
          <div className="layout">
            <section aria-labelledby="events-title">
              <h2 id="events-title">События</h2>
              <form className="filter" onSubmit={submit => {
                submit.preventDefault();
                run(() => loadEvents(filterInput.trim()));
              }}>
                <label>Год, месяц или день
                  <input value={filterInput} onChange={change => setFilterInput(change.target.value)}
                    placeholder="2026, 2026-04 или 2026-04-04" maxLength={10} spellCheck={false} />
                </label>
                <div className="actions">
                  <button disabled={busy}>Найти</button>
                  {dateFilter && (
                    <button className="secondary" type="button" disabled={busy} onClick={() => {
                      setFilterInput('');
                      run(() => loadEvents(''));
                    }}>Сбросить</button>
                  )}
                </div>
              </form>
              {dateFilter && <p className="filter-info">Дата начинается с {dateFilter}</p>}
              {events.length ? (
                <ul className="event-list">
                  {events.map(event => (
                    <EventCard key={event.id} event={event} busy={busy} onEdit={editEvent} onDelete={deleteEvent} />
                  ))}
                </ul>
              ) : <p className="empty">{dateFilter ? 'На эту дату событий нет.' : 'Событий пока нет.'}</p>}
            </section>
            <EventForm key={formKey} event={editing} busy={busy}
              onSave={saveEvent} onCancel={resetForm} formPanel={formPanel} />
          </div>
        )}
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);
