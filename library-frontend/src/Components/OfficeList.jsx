import { useEffect,useState } from "react";
import axios from "axios";


const API_URL = "http://localhost:8082/api/offices";
export default function OfficeList() {
    const [offices, setOffices] = useState([]);
    const [search, setSearch] = useState("");

    useEffect(() => {
        axios.get(`${API_URL}/all`)
            .then(response => {
                setOffices(response.data);
            })
            .catch(error => {
                console.error("There was an error fetching the offices!", error);
            });
    }, []);

const handleDelete = (id) =>{
    if (!window.confirm("Are you sure you want to delete this office?")) return;
    axios.delete(`${API_URL}/${id}`)
        .then(() => {
            setOffices(offices.filter(office => office.id !== id));
        })
        .catch(error => {
            console.error("There was an error deleting the office!", error);
        });
}
const handleUpdate = (id) => {
    console.log(`Update office with id: ${id}`);
}
const filteredOffices = offices.filter(office =>
    String(office.name).toLowerCase().includes(search.toLowerCase()) ||
    String(office.officeNumber).toLowerCase().includes(search.toLowerCase())
);

return (
    <div>
        <h1>Office List</h1>
        <input
            type="text"
            placeholder="Search offices..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
        />
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Office Number</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            {filteredOffices.map(office => (
                <tr key={office.id}>
                    <td>{office.id}</td>
                    <td>{office.name}</td>
                    <td>{office.officeNumber}</td>
                    <td>
                        <button onClick={() => handleUpdate(office.id)}>Update</button>
                        <button onClick={() => handleDelete(office.id)}>Delete</button>
                    </td>
                </tr>
            ))}
        </tbody>
    </table>
    </div>
);
}
