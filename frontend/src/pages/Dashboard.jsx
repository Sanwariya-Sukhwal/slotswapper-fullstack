// src/pages/Dashboard.jsx
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "../api/axiosInstance";

export default function Dashboard() {
  const navigate = useNavigate();
  const [events, setEvents] = useState([]);

  const loadEvents = async () => {
    try {
      const res = await axios.get("/events/me");
      setEvents(res.data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const deleteEvent = async (id) => {
    if (window.confirm("Delete this event?")) {
      try {
        await axios.delete(`/events/${id}`);
        loadEvents();
      } catch (err) {
        console.error(err);
      }
    }
  };

  return (
    <div className="container">
      <h2 className="page-title">My Events</h2>
      <button className="success-btn" onClick={() => navigate("/create-event")}>
        Add New Event
      </button>

      <ul className="event-list">
        {events.map((e) => (
          <li key={e.id} className="event-item">
            <span>{e.title} — <small>{e.status}</small></span>
            <div>
              <button className="primary-btn" onClick={() => navigate(`/update-event/${e.id}`)}>
                Update
              </button>
              <button className="danger-btn" onClick={() => deleteEvent(e.id)}>
                Delete
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
