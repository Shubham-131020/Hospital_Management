import React from "react";
import { Card, CardContent, Grid } from "@material-ui/core";
import Typography from "@material-ui/core/Typography";
import AppointmentCard from "./AppointmentCardForVisitsComponent";

export const VisitsComponent = ({ appointments }) => {
  return (
    <div>
      <Grid container spacing={3} direction="column" justify="center">
        {appointments && appointments.length > 0 ? (
          appointments.map((appointment) => (
            <Grid item xs={12} key={appointment.appointmentUUID}>
              <Card>
                <CardContent>
                  <Typography color="textSecondary" gutterBottom>
                    Appointment with {appointment.patientFirstName}{" "}
                    {appointment.patientSecondName}
                  </Typography>
                  <Grid container direction="row" spacing={3}>
                    <AppointmentCard appointment={appointment} />
                  </Grid>
                </CardContent>
              </Card>
            </Grid>
          ))
        ) : (
          <Typography color="textSecondary">No appointments found.</Typography>
        )}
      </Grid>
    </div>
  );
};

export default VisitsComponent;
