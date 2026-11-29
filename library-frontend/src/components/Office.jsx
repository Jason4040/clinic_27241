import { useEffect, useState } from "react";
import axios from "axios";

const API_URL = "/api/office";

function getErrorMessage(error) {
  if (axios.isAxiosError(error)) {
    const responseMessage = error.response?.data;
    if (typeof responseMessage === "string" && responseMessage.length > 0) {
      return responseMessage;
    }
  }

  return error instanceof Error ? error.message : "An unexpected error occurred.";
}

function Office() {
  const [offices, setOffices] = useState([]);
  const [officeNumber, setOfficeNumber] = useState("");
  const [officeName, setOfficeName] = useState("");
  const [search, setSearch] = useState("");
  const [submittedSearch, setSubmittedSearch] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [deletingOfficeNumber, setDeletingOfficeNumber] = useState(null);

  useEffect(() => {
    async function loadOffices() {
      try {
        const response = await axios.get(`${API_URL}/all`);
        setOffices(response.data);
      } catch (error) {
        setErrorMessage(`Unable to load offices: ${getErrorMessage(error)}`);
      } finally {
        setIsLoading(false);
      }
    }

    loadOffices();
  }, []);

  const filteredOffices =
    submittedSearch === null
      ? []
      : offices.filter((office) => {
          const query = submittedSearch.toLocaleLowerCase();
          const name = office.name ?? "";
          const number = String(office.officeNumber ?? "");
          return (
            name.toLocaleLowerCase().includes(query) ||
            number.toLocaleLowerCase().includes(query)
          );
        });

  async function saveOffice(event) {
    event.preventDefault();
    setErrorMessage("");
    setIsSaving(true);
    try {
      await axios.post(`${API_URL}/save`, {
        officeNumber: Number(officeNumber),
        name: officeName.trim(),
      });
      const savedOffice = {
        officeNumber: Number(officeNumber),
        name: officeName.trim(),
      };
      setOffices((currentOffices) => [...currentOffices, savedOffice]);
      setOfficeNumber("");
      setOfficeName("");
      window.alert("Office saved successfully");
    } catch (error) {
      setErrorMessage(`Unable to save office: ${getErrorMessage(error)}`);
    } finally {
      setIsSaving(false);
    }
  }

  function searchOffices(event) {
    event.preventDefault();
    const query = search.trim();
    if (!query) {
      setSubmittedSearch(null);
      setErrorMessage("Enter an office name or number to search.");
      return;
    }

    setErrorMessage("");
    setSubmittedSearch(query);
  }

  async function deleteOffice(officeNumber) {
    setDeletingOfficeNumber(officeNumber);
    setErrorMessage("");
    try {
      await axios.delete(`${API_URL}/${officeNumber}`);
      setOffices((currentOffices) =>
        currentOffices.filter((office) => office.officeNumber !== officeNumber),
      );
      window.alert("Office deleted successfully");
    } catch (error) {
      setErrorMessage(`Unable to delete office ${officeNumber}: ${getErrorMessage(error)}`);
    } finally {
      setDeletingOfficeNumber(null);
    }
  }

  return (
    <div>
      <h1>Office</h1>
      <form onSubmit={saveOffice}>
        <label htmlFor="office-number">Office Number </label>
        <input
          id="office-number"
          type="number"
          value={officeNumber}
          onChange={(event) => setOfficeNumber(event.target.value)}
          required
        />
        <br />
        <label htmlFor="office-name">Office Name </label>
        <input
          id="office-name"
          type="text"
          value={officeName}
          onChange={(event) => setOfficeName(event.target.value)}
          required
        />
        <br />
        <button type="submit" disabled={isSaving}>
          {isSaving ? "Saving..." : "Save"}
        </button>
      </form>

      <form onSubmit={searchOffices}>
        <label htmlFor="office-search">Search by office name or number </label>
        <input
          id="office-search"
          type="search"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <button type="submit">Search</button>
      </form>

      {errorMessage && <p role="alert">{errorMessage}</p>}

      {isLoading ? (
        <p>Loading offices...</p>
      ) : (
        <table className="office-table">
          <thead>
            <tr>
              <th>Office Number</th>
              <th>Office Name</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {filteredOffices.map((office) => (
              <tr key={office.id ?? office.officeNumber}>
                <td>{office.officeNumber}</td>
                <td>{office.name || "-"}</td>
                <td>
                  <button
                    type="button"
                    onClick={() => deleteOffice(office.officeNumber)}
                    disabled={deletingOfficeNumber === office.officeNumber}
                  >
                    {deletingOfficeNumber === office.officeNumber
                      ? "Deleting..."
                      : "Delete"}
                  </button>{" "}
                  <button type="button" disabled>
                    Update
                  </button>
                </td>
              </tr>
            ))}
            {submittedSearch === null && (
              <tr>
                <td colSpan="3">Search for an office to see results.</td>
              </tr>
            )}
            {submittedSearch !== null && filteredOffices.length === 0 && (
              <tr>
                <td colSpan="3">No offices match your search.</td>
              </tr>
            )}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default Office;
