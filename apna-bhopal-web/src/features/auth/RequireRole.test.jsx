import { act, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useLocation } from "react-router-dom";
import { RequireRole } from "./RequireRole";
import { authStore } from "./authStore";

function LoginProbe() {
  const { search } = useLocation();
  return <p>Login page {search}</p>;
}

function renderAt(path) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <Routes>
        <Route
          path="/owner"
          element={
            <RequireRole roles={["OWNER"]}>
              <p>Owner dashboard</p>
            </RequireRole>
          }
        />
        <Route path="/login" element={<LoginProbe />} />
      </Routes>
    </MemoryRouter>,
  );
}

describe("RequireRole", () => {
  afterEach(() => {
    // Clearing the external store notifies mounted React subscribers.
    act(() => authStore.clear());
  });

  it("sends a logged-out user to the owner login and remembers the page", () => {
    renderAt("/owner");
    expect(screen.getByText(/Login page/)).toHaveTextContent("role=OWNER");
    expect(screen.getByText(/Login page/)).toHaveTextContent("next=%2Fowner");
  });

  it("shows the page to a logged-in owner", () => {
    authStore.set("token", { id: 1, name: "Asha", email: "asha@example.com", mobile: null, role: "OWNER" });
    renderAt("/owner");
    expect(screen.getByText("Owner dashboard")).toBeInTheDocument();
  });

  it("explains when a customer opens an owner page", () => {
    authStore.set("token", { id: 2, name: "Ravi", email: "ravi@example.com", mobile: null, role: "CLIENT" });
    renderAt("/owner");
    expect(screen.getByText("Owner login chahiye")).toBeInTheDocument();
    expect(screen.queryByText("Owner dashboard")).not.toBeInTheDocument();
  });
});
