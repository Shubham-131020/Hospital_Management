import React from "react";
import { Card, CardContent, Grid } from "@material-ui/core";
import Typography from "@material-ui/core/Typography";

export const VisitsComponent = ({ appointments }) => {
  if (!Array.isArray(appointments) || appointments.length === 0) {
    return <Typography>No appointments found.</Typography>;
  }

  return (
    <Grid container spacing={3}>
      {appointments.map((appointment) => (
        <Grid item xs={12} sm={6} md={4} key={appointment.appointmentUUID}>
          <Card>
            <CardContent>
              <Typography color="textSecondary" gutterBottom>
                Appointment ID
              </Typography>
              <Typography variant="h6">
                {appointment.appointmentUUID}
              </Typography>

              <Typography color="textSecondary">Date & Time</Typography>
              <Typography variant="body2">
                {appointment.localDateTime}
              </Typography>

              <Typography color="textSecondary">Disease</Typography>
              <Typography variant="body2">{appointment.disease}</Typography>

              <Typography color="textSecondary">Doctor</Typography>
              <Typography variant="body2">
                {appointment.doctorFirstName} {appointment.doctorLastName}
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      ))}
    </Grid>
  );
};

export default VisitsComponent;
