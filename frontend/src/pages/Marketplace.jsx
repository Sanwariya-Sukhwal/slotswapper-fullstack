import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "../api/axiosInstance";

export default function Marketplace() {
  const [events, setEvents] = useState([]);
  const [myEventId, setMyEventId] = useState("");
  const navigate = useNavigate();

  const loadEvents = async () => {
    try {
      const res = await axios.get("/events/swappable");
      setEvents(res.data);
    } catch (err) {
      console.error("Failed to load events:", err);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const sendRequest = async (theirEventId) => {
    if (!myEventId) return alert("Enter your Event ID!");

    try {
      const dto = { myEventId: myEventId, theirEventId: theirEventId };
      await axios.post("/swap/request", dto);
      alert("Swap request sent!");
      // Redirect to Requests page to see status immediately
      navigate("/requests");
    } catch (err) {
      console.error("Failed to send request:", err);
      alert("Failed to send swap request");
    }
  };

  return (
    <div className="page-container">
      <h2 className="page-title">Marketplace</h2>
      <input
        type="number"
        placeholder="My Event ID"
        value={myEventId}
        onChange={(e) => setMyEventId(e.target.value)}
        className="input-field"
      />
      <ul className="event-list">
        {events.map((e) => (
          <li key={e.id} className="event-item">
            <span>{e.title} (Owner: {e.owner.name})</span>
            <button onClick={() => sendRequest(e.id)} className="primary-btn">
              Request Swap
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
}
